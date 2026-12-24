package com.fsd.dispatch.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 预测感知策略：委托 {@link RulePolicy} 再加站点预测压力惩罚（total = ruleTotal + forecastPressure × pressureWeight）。
 * 惩罚不乘优先级系数；压力全 0 时逐位等于 {@link RulePolicy}。纯函数，未注册为主 bean，仅用于影子/离线实验。
 */
public final class ForecastAwarePolicy implements DecisionPolicy {

    public static final String POLICY_ID = "FORECAST";
    public static final String POLICY_VERSION = "forecast-v1";

    /**
     * 默认压力权重。距离权重是 1.0/米，故 pressure=1.0 的惩罚 ≈ 100 米等效绕行——
     * 一个"值得为错峰多绕一点、但不至于压过真实可达性"的量级。可在构造时覆盖，供实验台扫描。
     */
    public static final double DEFAULT_PRESSURE_WEIGHT = 100.0D;

    private final RulePolicy rulePolicy;
    private final double pressureWeight;

    public ForecastAwarePolicy() {
        this(DEFAULT_PRESSURE_WEIGHT);
    }

    public ForecastAwarePolicy(double pressureWeight) {
        this(new RulePolicy(), pressureWeight);
    }

    ForecastAwarePolicy(RulePolicy rulePolicy, double pressureWeight) {
        this.rulePolicy = rulePolicy;
        this.pressureWeight = pressureWeight;
    }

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
        DecisionOutcome base = rulePolicy.decide(input);
        if (base.isEmpty() || pressureWeight == 0D) {
            return new DecisionOutcome(base.ranked(), POLICY_ID, POLICY_VERSION);
        }

        Map<DecisionInput.RankedCandidateIdentity, Double> pressureByIdentity = new HashMap<>();
        for (DecisionInput.CandidateState candidate : input.candidates()) {
            pressureByIdentity.put(candidate.identity(), candidate.forecastPressure());
        }

        List<RankedCandidate> adjusted = new ArrayList<>(base.ranked().size());
        for (RankedCandidate ranked : base.ranked()) {
            double pressure = pressureByIdentity.getOrDefault(ranked.identity(), 0D);
            double forecastPenalty = pressure * pressureWeight;
            adjusted.add(new RankedCandidate(ranked.identity(),
                    ranked.distanceScore(), ranked.socScore(), ranked.pluggedBonus(),
                    ranked.idleBonus(), ranked.priorityFactor(), forecastPenalty,
                    ranked.totalScore() + forecastPenalty));
        }
        adjusted.sort(RulePolicy.rankOrder());
        return new DecisionOutcome(adjusted, POLICY_ID, POLICY_VERSION);
    }
}
