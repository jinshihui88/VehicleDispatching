package com.fsd.admin.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;
import lombok.Data;

/** 站点 24 小时补能需求剖面；stale=true 表示数据超期，派单侧已回退纯阈值策略，前端应标注。 */
@Data
@Builder
public class AdminAnalyticsEnergyForecastStationItem {

    private Long parkId;

    private Long stationId;

    private String stationCode;

    private String modelVersion;

    /** 该站最新一行的生成时间。 */
    private LocalDateTime generatedAt;

    /** 最新一行是否已超期（超期即派单侧不再采纳）。 */
    private boolean stale;

    private int sampleCount;

    /** 剖面实际小时数；正常情况下为 24，缺小时不会补齐。 */
    private int hourCount;

    /** 全日 pressureP95 峰值。 */
    private BigDecimal peakPressureP95;

    /** 峰值压力所在小时（0-23）。 */
    private int peakHourOfDay;

    /** 全日 demandP90 峰值。 */
    private BigDecimal peakDemandP90;

    /** 峰值压力是否达阈值；仅供观察（当前阈值与压力量纲不一致），不作通过/失败判定。 */
    private boolean pressureThresholdExceeded;

    private List<AdminAnalyticsEnergyForecastHourPoint> hours;
}
