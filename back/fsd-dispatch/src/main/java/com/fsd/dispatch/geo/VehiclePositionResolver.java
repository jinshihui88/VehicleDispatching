package com.fsd.dispatch.geo;

import com.fsd.common.enums.VehicleLinkMode;
import com.fsd.dispatch.geo.ParkGeoTransformService.GeoPoint;
import com.fsd.dispatch.geo.ParkGeoTransformService.ParkPoint;
import com.fsd.vehicle.entity.VehicleEntity;
import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.stereotype.Service;

/**
 * 车辆位姿唯一取位口：t_vehicle.current_longitude/latitude 语义按接入链路而变（仿真车存 schematic 像素、真车存 GCJ-02），
 * 逐行用 {@link VehicleLinkMode#isSimulated(String)} 判定。
 * {@link #toPark(VehicleEntity)} 供像素空间消费者，{@link #toGeo(VehicleEntity)} 供经纬度消费者；
 * 换算域未配置时返回空，调用方按"位置未知"处理。
 */
@Service
public class VehiclePositionResolver {

    private final ParkGeoTransformService parkGeoTransformService;

    public VehiclePositionResolver(ParkGeoTransformService parkGeoTransformService) {
        this.parkGeoTransformService = parkGeoTransformService;
    }

    /** 该车的坐标列是否存 schematic 像素（仿真链路），否则存 GCJ-02。 */
    public boolean storesSchematicXy(VehicleEntity vehicle) {
        return VehicleLinkMode.isSimulated(vehicle.getLinkMode());
    }

    /** 像素位（schematic x/y），供路由/吸附/渲染。列缺失或换算域不可用时返回空。 */
    public Optional<ParkPoint> toPark(VehicleEntity vehicle) {
        return toPark(vehicle.getLinkMode(), vehicle.getCurrentLongitude(), vehicle.getCurrentLatitude());
    }

    /** 同上，供只有 DTO（非实体）的消费者复用同一条判定。 */
    public Optional<ParkPoint> toPark(String linkMode, BigDecimal lng, BigDecimal lat) {
        if (lng == null || lat == null) {
            return Optional.empty();
        }
        if (VehicleLinkMode.isSimulated(linkMode)) {
            return Optional.of(new ParkPoint(lng, lat));
        }
        return parkGeoTransformService.fromGcj02(lng, lat);
    }

    /** GCJ-02 位（真实经纬度），供 haversine 距离与对外位置。 */
    public Optional<GeoPoint> toGeo(VehicleEntity vehicle) {
        return toGeo(vehicle.getLinkMode(), vehicle.getCurrentLongitude(), vehicle.getCurrentLatitude());
    }

    public Optional<GeoPoint> toGeo(String linkMode, BigDecimal lng, BigDecimal lat) {
        if (lng == null || lat == null) {
            return Optional.empty();
        }
        if (!VehicleLinkMode.isSimulated(linkMode)) {
            return Optional.of(new GeoPoint(lng, lat));
        }
        return parkGeoTransformService.toGcj02(lng, lat);
    }
}
