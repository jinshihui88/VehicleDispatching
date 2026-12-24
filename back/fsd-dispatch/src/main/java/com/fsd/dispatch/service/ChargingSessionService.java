package com.fsd.dispatch.service;

import com.fsd.dispatch.entity.ChargingSessionEntity;
import java.util.List;
import java.util.Optional;

public interface ChargingSessionService {

    ChargingSessionEntity startSession(Long parkId, Long vehicleId, Long parkingSlotId, Long chargingPileId, int startSoc);

    void completeActiveSession(Long vehicleId, int endSoc);

    Optional<ChargingSessionEntity> findActiveByVehicle(Long vehicleId);

    /** 预测未来 lookaheadMinutes 分钟内需要充电的车辆数。 */
    int predictChargingDemand(Long parkId, int lookaheadMinutes);

    /**
     * 智能分配充电桩
     * @param vehicleId 车辆ID
     * @return 推荐的充电桩ID，null表示无可用桩
     */
    Long recommendChargingPile(Long vehicleId);

    /**
     * 获取充电排队队列（按优先级排序）
     * @param parkId 园区ID
     * @return 按优先级排序的待充电车辆列表
     */
    List<Long> getChargingQueue(Long parkId);

    /** 到最近空闲充电桩的距离（米）；无可用桩返回 {@link Double#MAX_VALUE}，供 SOC 全链路计算。 */
    double estimateDistanceToNearestChargingPile(Long parkId, java.math.BigDecimal fromLng, java.math.BigDecimal fromLat);

    /** 将超时未完成的 ACTIVE 充电会话标为 TIMED_OUT 并释放车辆为 IDLE；返回超时会话数。 */
    int timeoutStaleChargingSessions();
}
