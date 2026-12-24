package com.fsd.dispatch.fleet;

import com.fsd.dispatch.vo.ParkStationResponse;
import com.fsd.vehicle.entity.VehicleEntity;

/** 叠石桥地理仿真车队（ZJF-AV-*）判定；示意池 PARK-* 已删除。 */
public final class PilotFleetSupport {

    public static final String GEO_VEHICLE_PREFIX = "ZJF-AV-";

    private PilotFleetSupport() {
    }

    public static boolean isPilotSimVehicleCode(String vehicleCode) {
        return isGeoPilotVehicleCode(vehicleCode);
    }

    public static boolean isGeoPilotVehicleCode(String vehicleCode) {
        return vehicleCode != null && vehicleCode.startsWith(GEO_VEHICLE_PREFIX);
    }

    public static boolean isGeoPilotVehicle(VehicleEntity vehicle) {
        return vehicle != null && isGeoPilotVehicleCode(vehicle.getVehicleCode());
    }

    public static boolean isGeoDeliveryStation(ParkStationResponse station) {
        if (station == null) {
            return false;
        }
        if ("ZJF".equals(station.getArea())) {
            return true;
        }
        String code = station.getStationCode();
        return code != null && code.startsWith("ZJF-");
    }

    /** 只有地理池可派单：示意池已删，历史遗留的 {@code PARK-*} 车不再参与撮合。 */
    public static boolean matchesOrderFleet(VehicleEntity vehicle) {
        return isGeoPilotVehicle(vehicle);
    }
}
