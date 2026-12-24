package com.fsd.dispatch.service;

import com.fsd.dispatch.entity.ParkingSlotEntity;
import com.fsd.dispatch.vo.ParkPointResponse;
import java.util.List;
import java.util.Optional;

/**
 * Vehicle ↔ parking slot / charging pile binding (P2-03, P2-SLOT).
 */
public interface ParkingFacilityService {

    Optional<ParkingSlotEntity> findSlotByVehicle(Long vehicleId);

    void releaseByVehicle(Long vehicleId);

    void markCharging(Long parkId, Long vehicleId, String slotCode);

    void occupyPluggedStandby(Long parkId, Long vehicleId, String slotCode);

    /**
     * Atomically reserve a free slot for a vehicle (P2-SLOT).
     *
     * @return true when reservation succeeds
     */
    boolean reserveSlot(Long parkId, Long vehicleId, String slotCode);

    /**
     * Clears RESERVED bindings for the vehicle without ending an active
     * charging session on occupied slots.
     */
    void releaseReservation(Long vehicleId);

    /**
     * 只释放这台车预留中的 STANDBY 位（不动桩位与会话）：去充电的车应让出待命位，但需保留刚 RESERVED 的桩位。
     * 判据必须是车位编码而非 slot_type（母港桩绑在 STANDBY 型车位上）。
     */
    void releaseSlotReservation(Long vehicleId, String slotCode);

    /**
     * 释放无依据的补能位占用，返回释放条数。须同时满足：① 该车无 ACTIVE 充电会话；② 该车不在该位坐标上。
     * 仅会话侧有超时回收，补能完成路径遗漏会导致桩位永久 RESERVED/OCCUPIED 无法再分配。
     */
    int releaseOrphanEnergySlots();

    /**
     * Reserve preferred charging slot, or the next free charging bay in the park.
     */
    Optional<ParkPointResponse> reserveChargingSlot(Long parkId, Long vehicleId, String preferredSlotCode);

    /**
     * 带起点坐标的选桩：按预计完成时间（行驶 + 按 max_power_kw 折算充电）升序尝试，忙桩不进候选；
     * preferredSlotCode 优先以保粘滞。
     */
    Optional<ParkPointResponse> reserveChargingSlot(Long parkId, Long vehicleId, String preferredSlotCode,
                                                    Double fromX, Double fromY);

    /** 空闲车占一个 STANDBY 位（已占则续用），返回车位坐标；无空闲位返回空由调用方兜底。 */
    Optional<ParkPointResponse> reserveStandbySlot(Long parkId, Long vehicleId);

    /** 园区全部 STANDBY 车位（按 sort_order 升序，不占用），供车队首次铺设时按序号分配初始位置。 */
    List<ParkPointResponse> listStandbySlots(Long parkId);

    /** 园区全部车位（待命位 + 桩位，含状态与占用者车号），供地图画车位层；空位也返回。 */
    List<ParkPointResponse> listSlotMarkers(Long parkId);
}
