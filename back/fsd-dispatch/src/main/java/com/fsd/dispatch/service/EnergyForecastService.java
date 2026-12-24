package com.fsd.dispatch.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** 补能需求预测只读入口（离线脚本写入 t_energy_forecast）：预测缺失/超期时退化为"无压力"，不影响补能安全决策。 */
public interface EnergyForecastService {

    /** 预测读取是否开启（配置开关）。 */
    boolean isEnabled();

    /** 指定日期的当前小时、指定站点的预测；无数据或已超期返回空。 */
    Optional<StationDemandForecast> currentHourForecast(LocalDate date, Long parkId, Long stationId);

    /** 园区当前小时的最大到站压力（各站 pressureP95 取最大）；无数据返回 0。 */
    double parkPressure(LocalDate date, Long parkId);

    /** 解析 parkPressure 返回 0 的具体原因（开关关闭/无行/无当前小时/已超期），区分"空闲"与"日作业没跑"。 */
    ForecastStatus parkForecastStatus(LocalDate date, Long parkId);

    /** 是否因补能高峰推迟返充：SOC 距临界不足 deferMarginSoc 或无预测数据时永不推迟；退化原因由 EnergyForecastMetrics 可观测。 */
    boolean shouldDeferReturnToCharge(LocalDate date, Long parkId, Integer batteryLevel);

    /** 园区各站点 24 小时需求剖面（管理端）：不过滤当前小时，同小时多版本取 generatedAt 最新；超期由 stale() 标出而不隐藏。 */
    List<StationHourlyProfile> parkHourlyProfiles(LocalDate date, Long parkId);

    /** 预测可用的五种口径之一；顺序即诊断顺序，见 {@link #parkForecastStatus}。 */
    enum ForecastAvailability {
        /** {@code fsd.energy-forecast.enabled=false}：人为关掉读取。 */
        DISABLED,
        /** 当天该园区一行都没有 —— 日作业没跑、跑失败，或日期/园区对不上。 */
        NO_ROWS,
        /** 当天有行但没有当前小时的行 —— 剖面缺该小时，或生成端与服务端时钟不一致。 */
        NOT_THIS_HOUR,
        /** 当天有行，但没有任何行落在 {@code max-data-age-hours} 窗口内 —— 日作业至少停了这么久。 */
        STALE,
        /** 新鲜且覆盖当前小时，压力值可用。 */
        FRESH
    }

    /** 预测可用性解析结果：当天行数、当前小时有效行数、最新生成时间、压力值与当日逐小时压力中位数。 */
    record ForecastStatus(ForecastAvailability availability,
                          Long parkId,
                          LocalDate forecastDate,
                          int hourOfDay,
                          int rowsForDate,
                          int rowsForHour,
                          LocalDateTime newestGeneratedAt,
                          int maxDataAgeHours,
                          double pressure,
                          double dayMedianPressure) {

        public boolean usable() {
            return availability == ForecastAvailability.FRESH;
        }

        /** 当前小时相对当日中位的 prominence：中位为 0 而当前非 0 返回 +∞（最尖锐高峰）；两者皆 0 返回 1。 */
        public double peakRatio() {
            if (dayMedianPressure <= 0D) {
                return pressure > 0D ? Double.POSITIVE_INFINITY : 1D;
            }
            return pressure / dayMedianPressure;
        }

        /** 一行中文说明，直接进日志/告警，不再要求读代码才能判断退化原因。 */
        public String explain() {
            return switch (availability) {
                case DISABLED -> "预测读取开关已关闭（fsd.energy-forecast.enabled=false）";
                case NO_ROWS -> "t_energy_forecast 在 " + forecastDate + " 无 park=" + parkId
                        + " 的行——日作业未运行、运行失败，或日期/园区对不上";
                case NOT_THIS_HOUR -> forecastDate + " 有 " + rowsForDate + " 行且都在 "
                        + maxDataAgeHours + "h 有效期内，但没有当前小时 " + hourOfDay + " 的行（最新生成时间："
                        + generatedText() + "）——剖面缺该小时或生成端与服务端时钟不一致";
                case STALE -> forecastDate + " 有 " + rowsForDate + " 行，但没有一行落在 "
                        + maxDataAgeHours + "h 有效期内（最新 generated_at=" + generatedText()
                        + "）——日作业至少已停摆这么久";
                case FRESH -> "可用：小时 " + hourOfDay + " 共 " + rowsForHour + " 行，pressureP95 最大 "
                        + fmt(pressure) + "，当日逐小时中位 " + fmt(dayMedianPressure)
                        + "，prominence " + String.format("%.2f", peakRatio()) + "x";
            };
        }

        private static String fmt(double value) {
            return String.format("%.2f", value);
        }

        private String generatedText() {
            return newestGeneratedAt == null ? "未知，行未写 generated_at" : newestGeneratedAt.toString();
        }
    }

    /** 单站单小时的需求点。 */
    record HourlyDemandPoint(int hourOfDay,
                             BigDecimal demandP50,
                             BigDecimal demandP90,
                             BigDecimal pressureP95) {
    }

    /**
     * 单站 24 小时剖面。
     *
     * @param stale 该站最新一行的 {@code generatedAt} 是否已超出 {@code max-data-age-hours}
     */
    record StationHourlyProfile(Long parkId,
                                Long stationId,
                                String stationCode,
                                LocalDate forecastDate,
                                int sampleCount,
                                String modelVersion,
                                LocalDateTime generatedAt,
                                boolean stale,
                                List<HourlyDemandPoint> hours) {
    }

    /** 单站补能需求预测：demandP50/P90（次/小时）、滑动窗口 P95 压力峰值、样本数与模型版本。 */
    record StationDemandForecast(Long parkId,
                                 Long stationId,
                                 String stationCode,
                                 LocalDate forecastDate,
                                 int hourOfDay,
                                 BigDecimal demandP50,
                                 BigDecimal demandP90,
                                 BigDecimal pressureP95,
                                 int sampleCount,
                                 String modelVersion) {
    }
}
