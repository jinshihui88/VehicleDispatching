package com.fsd.dispatch.service;

import com.fsd.dispatch.entity.BatterySwapSessionEntity;
import java.util.Optional;

public interface BatterySwapSessionService {

    BatterySwapSessionEntity startSession(Long parkId, Long vehicleId, Long cabinetId, int startSoc);

    void completeActiveSession(Long vehicleId);

    Optional<BatterySwapSessionEntity> findActiveByVehicle(Long vehicleId);

    /** 当前换电中的车数（IN_PROGRESS）：换电容量按柜的 slot_count 计，选柜前须查询以免全部导到最近一台排队。 */
    long countActiveAtCabinet(Long cabinetId);
}
