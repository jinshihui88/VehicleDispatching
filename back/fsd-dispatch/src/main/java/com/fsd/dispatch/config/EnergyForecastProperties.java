package com.fsd.dispatch.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/** 补能需求预测配置：默认读取，预测表为空时视为"无压力"，不改变原有派单/补能语义。 */
@Data
@Component
@ConfigurationProperties(prefix = "fsd.energy-forecast")
public class EnergyForecastProperties {

    /** 预测读取总开关。 */
    private boolean enabled = true;

    /** 是否允许在高压力时段推迟返充（错峰补能）。 */
    private boolean deferReturnEnabled = true;

    /** 压力绝对阈值（该站该小时开始的充电会话数）；单独使用易在压测夹具上恒成立，需配合 {@link #minPeakPressureRatio}。 */
    private double pressureThreshold = 2.0D;

    /**
     * 高峰相对判据：当前小时压力须达当日逐小时峰值中位数的该倍数；≤0 关闭，退回纯绝对阈值。
     * 避免平坦剖面下绝对阈值全天触发、错峰返充整天推迟。
     */
    private double minPeakPressureRatio = 1.5D;

    /** 推迟返充所需的最小 SOC 余量（相对 criticalSocThreshold）；余量不足则安全优先、立即返充。 */
    private int deferMarginSoc = 10;

    /** 预测数据最大有效期（小时）；超过则忽略该预测。 */
    private int maxDataAgeHours = 24;
}
