package com.fsd.admin.vo;

import java.util.List;
import lombok.Builder;
import lombok.Data;

/** 站点×小时订单需求聚合：按 pickupNodeCode 与 createdAt 本地小时统计，页面与导出共用。 */
@Data
@Builder
public class AdminAnalyticsStationHourResponse {

    private String period;

    private List<Row> rows;

    @Data
    @Builder
    public static class Row {

        private String station;

        private int hour;

        private long orders;
    }
}
