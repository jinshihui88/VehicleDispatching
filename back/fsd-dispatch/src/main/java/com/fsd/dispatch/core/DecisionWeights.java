package com.fsd.dispatch.core;

/** 不可变打分权重：外层完成档案覆盖、YAML 默认与灰度解析，内核只吃确定权重以保证离线回放可复现。 */
public record DecisionWeights(double weightDistance,
                              double weightSocMargin,
                              double weightPluggedStandbyBonus,
                              double weightFairness,
                              double maxIdleBonus,
                              int fullSoc,
                              double priorityHighFactor,
                              double priorityLowFactor,
                              double peakSocDamping,
                              double pluggedBonusFalloffMetres) {

    public static final double DEFAULT_PRIORITY_HIGH_FACTOR = 0.7D;
    public static final double DEFAULT_PRIORITY_LOW_FACTOR = 1.3D;
    public static final double DEFAULT_PEAK_SOC_DAMPING = 0.7D;
    public static final double DEFAULT_PLUGGED_BONUS_FALLOFF_METRES = 500D;
}
