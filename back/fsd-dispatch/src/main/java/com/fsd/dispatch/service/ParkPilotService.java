package com.fsd.dispatch.service;

import com.fsd.dispatch.vo.ParkGeofenceResponse;
import com.fsd.dispatch.vo.ParkLayoutResponse;
import com.fsd.dispatch.vo.ParkOrderSnapshotListResponse;
import com.fsd.dispatch.vo.ParkOverviewResponse;
import com.fsd.dispatch.vo.ParkResponse;
import com.fsd.dispatch.vo.ParkStationResponse;
import com.fsd.dispatch.vo.ParkTrackResponse;
import com.fsd.dispatch.vo.ParkVehicleSnapshotResponse;
import com.fsd.vehicle.entity.VehicleEntity;
import java.util.List;

public interface ParkPilotService {

    List<ParkResponse> listParks();

    ParkLayoutResponse getLayout();

    ParkLayoutResponse getLayout(Long parkId);

    List<ParkStationResponse> listStations();

    List<ParkStationResponse> listStations(Long parkId);

    ParkStationResponse getStation(Long stationId);

    VehicleEntity selectNearestVehicle(List<VehicleEntity> candidates, Long stationId);

    List<ParkVehicleSnapshotResponse> listVehicleSnapshots();

    List<ParkVehicleSnapshotResponse> listVehicleSnapshots(Long parkId);

    /**
     * 大屏/工作台的整园订单快照：最多 {@code 20} 条，读的是"非终态 OR 24h 内动过"的一个固定候选窗，
     * 不是全表 —— 所以 {@code truncated=true} 时这份列表只代表窗内可见单量，历史单走报表/分页接口。
     */
    ParkOrderSnapshotListResponse listOrderSnapshots();

    default ParkOrderSnapshotListResponse listOrderSnapshots(Long parkId) {
        return listOrderSnapshots();
    }

    List<ParkGeofenceResponse> listGeofences(Long parkId);

    /**
     * 移动端追踪聚合读：按 orderId 命中本园区订单（缺省取最近进行中单）及对应车辆；recentLimit 裁到 1–20。
     * 只回这一单与最近几单精简行，替代整园轮询。
     */
    ParkTrackResponse buildTrackSnapshot(Long parkId, Long orderId, int recentLimit);

    List<ParkOverviewResponse> listParkOverview();
}
