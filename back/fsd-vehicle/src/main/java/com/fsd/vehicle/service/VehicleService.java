package com.fsd.vehicle.service;

import com.fsd.vehicle.dto.VehicleReportRequest;
import com.fsd.vehicle.entity.VehicleEntity;
import com.fsd.vehicle.vo.VehicleSummaryResponse;
import java.util.List;

public interface VehicleService {

    VehicleEntity getById(Long vehicleId);

    VehicleEntity getByVehicleCode(String vehicleCode);

    List<VehicleEntity> listAssignableVehicles();

    void occupyVehicle(Long vehicleId, Long taskId, Long orderId);

    /**
     * 抢车"预期内失败"版本：抢不到返回 false 不抛异常，避免异常跨 @Transactional 把调用方共享事务标 rollback-only；
     * 人工指定车辆仍用 {@link #occupyVehicle} 让失败可见。
     */
    boolean tryOccupyVehicle(Long vehicleId, Long taskId, Long orderId);

    void releaseVehicle(Long vehicleId, String nextDispatchStatus);

    /**
     * 将车辆 dispatchStatus 置为 UNAVAILABLE（紧急停车）。
     * 用于围栏 BLOCK 级别响应或其他安全场景。仅更新状态，不清理 currentTaskId/currentOrderId
     * （由后续任务取消流程负责清理），避免掩盖进行中的任务上下文。
     */
    void markUnavailable(Long vehicleId);

    VehicleEntity updateSnapshot(VehicleReportRequest request);

    VehicleSummaryResponse getSummary();

    VehicleSummaryResponse getSummary(Long parkId);
}
