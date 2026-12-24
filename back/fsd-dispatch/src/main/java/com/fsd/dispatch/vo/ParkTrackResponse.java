package com.fsd.dispatch.vo;

import java.util.List;
import lombok.Builder;
import lombok.Data;

/**
 * 移动端追踪聚合响应：一条完整订单 + 一辆完整车 + 最近若干单精简行（不含站点对象与折线），
 * 替代手机页每 1.5s 整园轮询（/park/orders + /park/vehicles）。
 */
@Data
@Builder
public class ParkTrackResponse {

    /** 正在追踪的这一单（完整快照：取送点对象、时间线、阶段）。没有可追踪订单时为 null。 */
    private ParkOrderSnapshotResponse order;

    /** 派给这一单的那台车（完整快照，含它的轨迹与规划线）。未派车或车不可监测时为 null。 */
    private ParkVehicleSnapshotResponse vehicle;

    /** 最近若干单的精简行，只服务页面上的订单切换与"还有单在跑吗"。 */
    private List<RecentOrder> recentOrders;

    /** 园区进行中订单总数：recentOrders 被 limit 截断，单独给一个走 idx_status_created_at 的 COUNT 以免少报。 */
    private Long activeCount;

    /**
     * 精简行。刻意不嵌 {@link ParkStationResponse}：前端只用 stationCode/area 判"是不是真实地图的
     * 那一档订单"（{@code isGeoDeliveryStation}），以及用 orderNo 画切换芯片。
     */
    @Data
    @Builder
    public static class RecentOrder {

        private Long orderId;

        private String orderNo;

        private String orderStatus;

        /** 由订单与任务推出来的阶段（不含车队实时阶段）：够用于"是否还在进行"的过滤。 */
        private String runtimeStage;

        private Long vehicleId;

        private String pickupStationCode;

        private String pickupStationArea;

        private String dropoffStationCode;

        private String dropoffStationArea;
    }
}
