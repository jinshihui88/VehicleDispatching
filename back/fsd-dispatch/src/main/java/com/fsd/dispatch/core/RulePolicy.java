package com.fsd.dispatch.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * 规则策略：现有打分算式等价迁移，总分越小越优。
 * 优先级用乘法系数；高峰只削弱 SOC 惩罚；插电奖励需插电+STANDBY+满电同时成立且随距离线性衰减。
 */
public final class RulePolicy implements DecisionPolicy {

    public static final String POLICY_ID = "RULE";
    public static final String POLICY_VERSION = "rule-v1";

    @Override
    public String id() {
        return POLICY_ID;
    }

    @Override
    public String version() {
        return POLICY_VERSION;
    }

    @Override
    public DecisionOutcome decide(DecisionInput input) {
        DecisionWeights weights = input.weights();
        double priorityFactor = resolvePriorityFactor(input.orderPriority(), weights);
        List<RankedCandidate> ranked = new ArrayList<>(input.candidates().size());
        for (DecisionInput.CandidateState candidate : input.candidates()) {
            ranked.add(score(candidate, input.peakMode(), input.peakDistanceFactor(), weights, priorityFactor));
        }
        ranked.sort(rankOrder());
        return new DecisionOutcome(ranked, POLICY_ID, POLICY_VERSION);
    }

    /** 排序：总分升序，并列按 vehicleCode 字典序（vehicleId 兜底防脏数据 NPE），与查询顺序无关。 */
    static Comparator<RankedCandidate> rankOrder() {
        return Comparator.comparingDouble(RankedCandidate::totalScore)
                .thenComparing(RankedCandidate::vehicleCode, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(RankedCandidate::vehicleId, Comparator.nullsLast(Comparator.naturalOrder()));
    }

    private RankedCandidate score(DecisionInput.CandidateState candidate, boolean peakMode,
                                  double peakDistanceFactor, DecisionWeights weights, double priorityFactor) {
        double distanceScore = candidate.roadDistanceMetres() * weights.weightDistance();
        // 非高峰时外层解析出来的就是 1.0，这里不再分支
        distanceScore *= peakDistanceFactor;
        double socScore = (weights.fullSoc() - candidate.soc()) * weights.weightSocMargin();
        if (peakMode) {
            socScore *= weights.peakSocDamping();
        }
        double pluggedBonus = 0D;
        if (candidate.pluggedFullStandby() && candidate.soc() == weights.fullSoc()) {
            pluggedBonus = weights.weightPluggedStandbyBonus()
                    * Math.max(0D, 1D - candidate.roadDistanceMetres() / weights.pluggedBonusFalloffMetres());
        }
        double idleBonus = candidate.idleMinutes() > 0
                ? Math.min(candidate.idleMinutes() * weights.weightFairness(), weights.maxIdleBonus())
                : 0D;
        double total = (distanceScore + socScore - pluggedBonus - idleBonus) * priorityFactor;
        return new RankedCandidate(candidate.identity(), distanceScore, socScore,
                pluggedBonus, idleBonus, priorityFactor, total);
    }

    static double resolvePriorityFactor(String priority, DecisionWeights weights) {
        if ("HIGH".equalsIgnoreCase(priority)) {
            return weights.priorityHighFactor();
        } else if ("LOW".equalsIgnoreCase(priority)) {
            return weights.priorityLowFactor();
        }
        return 1D;
    }

    /** 决策解释原文，与修复前 {@code DispatchVehicleAssignServiceImpl} 的格式逐字一致。 */
    public static String explain(RankedCandidate best, boolean geoBlendOn, boolean mapfOn) {
        return String.format(Locale.ROOT,
                "Selected %s: distance=%.1f, socPenalty=%.1f, pluggedBonus=%.1f, idleBonus=%.1f, priorityFactor=%.2f, total=%.1f%s%s",
                best.vehicleCode(),
                best.distanceScore(),
                best.socScore(),
                best.pluggedBonus(),
                best.idleBonus(),
                best.priorityFactor(),
                best.totalScore(),
                geoBlendOn ? ", geoBlend=on" : "",
                mapfOn ? ", mapf=on" : "");
    }
}
