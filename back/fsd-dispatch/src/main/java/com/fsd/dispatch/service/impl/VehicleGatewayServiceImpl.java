package com.fsd.dispatch.service.impl;

import com.fsd.common.enums.VehicleLinkMode;
import com.fsd.common.exception.BusinessException;
import com.fsd.dispatch.dto.VehicleTelemetryRequest;
import com.fsd.dispatch.fleet.FleetAdapterRegistry;
import com.fsd.dispatch.fleet.real.RealFleetAdapter;
import com.fsd.dispatch.infra.VehicleTelemetryIdempotencyService;
import com.fsd.dispatch.geo.ParkGeoTransformService;
import com.fsd.dispatch.service.VehicleGatewayService;
import com.fsd.vehicle.dto.VehicleReportRequest;
import com.fsd.vehicle.entity.VehicleEntity;
import com.fsd.vehicle.service.VehicleReportService;
import com.fsd.vehicle.service.VehicleService;
import com.fsd.vehicle.vo.VehicleReportResponse;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VehicleGatewayServiceImpl implements VehicleGatewayService {

    private final VehicleService vehicleService;
    private final VehicleReportService vehicleReportService;
    private final FleetAdapterRegistry fleetAdapterRegistry;
    private final VehicleTelemetryIdempotencyService telemetryIdempotencyService;
    private final ParkGeoTransformService parkGeoTransformService;

    public VehicleGatewayServiceImpl(VehicleService vehicleService,
                                     VehicleReportService vehicleReportService,
                                     FleetAdapterRegistry fleetAdapterRegistry,
                                     VehicleTelemetryIdempotencyService telemetryIdempotencyService,
                                     ParkGeoTransformService parkGeoTransformService) {
        this.vehicleService = vehicleService;
        this.vehicleReportService = vehicleReportService;
        this.fleetAdapterRegistry = fleetAdapterRegistry;
        this.telemetryIdempotencyService = telemetryIdempotencyService;
        this.parkGeoTransformService = parkGeoTransformService;
    }

    @Override
    @Transactional
    public void ingestTelemetry(VehicleTelemetryRequest request) {
        if (!telemetryIdempotencyService.markIfFirstTelemetry(request)) {
            return;
        }
        VehicleEntity vehicle = vehicleService.getByVehicleCode(request.getVehicleCode());
        assertRealVehicle(vehicle);
        RealFleetAdapter adapter = fleetAdapterRegistry.require(VehicleLinkMode.REAL, RealFleetAdapter.class);
        if (!adapter.ingestTelemetry(vehicle, request)) {
            return;
        }
        vehicle.setBatteryLevel(request.getSoc());
        BigDecimal[] gcj = resolveGcj02(request);
        vehicle.setCurrentLongitude(gcj[0]);
        vehicle.setCurrentLatitude(gcj[1]);
        vehicle.setLastReportTime(request.getReportTime());
        vehicleService.updateSnapshot(buildSnapshotRequest(vehicle, request, gcj[0], gcj[1]));
    }

    /**
     * 真车上报坐标契约：longitude/latitude 即 GCJ-02 直接入库；缺失时按 x/y（schematic 像素）经园区变换反算；
     * 两者皆无则拒绝入库，避免把像素当经纬度静默写坏。
     */
    private BigDecimal[] resolveGcj02(VehicleTelemetryRequest request) {
        if (request.getLongitude() != null && request.getLatitude() != null) {
            return new BigDecimal[]{request.getLongitude(), request.getLatitude()};
        }
        return parkGeoTransformService.toGcj02(request.getX(), request.getY())
                .map(point -> new BigDecimal[]{point.longitude(), point.latitude()})
                .orElseThrow(() -> new BusinessException("VEHICLE_GEO_UNRESOLVED",
                        "Real vehicle telemetry must carry GCJ-02 longitude/latitude, or the park"
                                + " coordinate transform must be enabled to derive them from x/y"));
    }

    @Override
    @Transactional
    public VehicleReportResponse handleReport(VehicleReportRequest request) {
        VehicleEntity vehicle = vehicleService.getByVehicleCode(request.getVehicleCode());
        assertRealVehicle(vehicle);
        return vehicleReportService.handleReport(request);
    }

    private void assertRealVehicle(VehicleEntity vehicle) {
        String linkMode = vehicle.getLinkMode() == null || vehicle.getLinkMode().isBlank()
                ? VehicleLinkMode.SIM.name()
                : vehicle.getLinkMode();
        if (!VehicleLinkMode.REAL.name().equals(linkMode)) {
            throw new BusinessException("VEHICLE_NOT_REAL", "Vehicle is not configured for real gateway access");
        }
    }

    private VehicleReportRequest buildSnapshotRequest(VehicleEntity vehicle, VehicleTelemetryRequest request,
                                                      BigDecimal longitude, BigDecimal latitude) {
        VehicleReportRequest snapshot = new VehicleReportRequest();
        snapshot.setVehicleCode(vehicle.getVehicleCode());
        snapshot.setOnlineStatus(vehicle.getOnlineStatus());
        snapshot.setDispatchStatus(vehicle.getDispatchStatus());
        snapshot.setLatitude(latitude);
        snapshot.setLongitude(longitude);
        snapshot.setBatteryLevel(request.getSoc());
        snapshot.setReportTime(request.getReportTime());
        snapshot.setReportType("TELEMETRY");
        return snapshot;
    }
}
