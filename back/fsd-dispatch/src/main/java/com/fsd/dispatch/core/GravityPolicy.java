package com.fsd.dispatch.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 需求引力 / 运力压力策略：委托 {@link RulePolicy}，
 * total = ruleTotal + W_pull × d×w/max(s,1) − W_attr × d/(r_km+ε_km)²。
 * 距离用 km（用米会把引力项平方压死），ε 默认 0.05km；两项均不乘优先级系数。
 * 只重排调用方候选（硬约束在候选构建时已过滤）；无引力事实时逐位等于 {@link RulePolicy}。
 * 快照 forecastPenalty 槽位承载净引力调整（pull − attr，可负）。
 */
public final class GravityPolicy implements DecisionPolicy {

    public static final String POLICY_ID = "GRAVITY";
    public static final String POLICY_VERSION = "gravity-v1";

    /** 拉离惩罚权重（米等效）。供给 1 台、在窗需求 3 单的站区 ≈ 300 m 等效惩罚——值得绕但压不过硬约束。 */
    public static final double DEFAULT_PULL_WEIGHT = 100.0D;

    /** 目的地引力权重（米等效）。attraction 量纲是 单/km²，× 权重后折成米等效抵扣。 */
    public static final double DEFAULT_ATTRACTION_WEIGHT = 50.0D;

    /** 引力公式的距离平滑项（km）：只防 0 距离爆炸，取值远小于最近站距量级，不改变单调性。 */
    public static final double DEFAULT_EPSILON_KM = 0.05D;

    private final RulePolicy rulePolicy;
    private final double pullWeight;
    private final double attractionWeight;
    private final double epsilonKm;

    public GravityPolicy() {
        this(DEFAULT_PULL_WEIGHT, DEFAULT_ATTRACTION_WEIGHT, DEFAULT_EPSILON_KM);
    }

    public GravityPolicy(double pullWeight, double attractionWeight) {
        this(pullWeight, attractionWeight, DEFAULT_EPSILON_KM);
    }

    GravityPolicy(double pullWeight, double attractionWeight, double epsilonKm) {
        this.rulePolicy = new RulePolicy();
        this.pullWeight = pullWeight;
        this.attractionWeight = attractionWeight;
        this.epsilonKm = epsilonKm;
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
        if (base.isEmpty() || !anyGravity(input)) {
            // 构造保证的失败回退：没有任何引力事实 ⇒ 逐位等于 RULE（只换策略标识）
            return new DecisionOutcome(base.ranked(), POLICY_ID, POLICY_VERSION);
        }
        Map<DecisionInput.RankedCandidateIdentity, Double> distanceById = new HashMap<>();
        Map<DecisionInput.RankedCandidateIdentity, DecisionInput.GravityView> gravityById = new HashMap<>();
        for (DecisionInput.CandidateState candidate : input.candidates()) {
            distanceById.put(candidate.identity(), candidate.roadDistanceMetres());
            gravityById.put(candidate.identity(),
                    candidate.gravity() == null ? DecisionInput.GravityView.NONE : candidate.gravity());
        }

        List<RankedCandidate> adjusted = new ArrayList<>(base.ranked().size());
        for (RankedCandidate ranked : base.ranked()) {
            DecisionInput.GravityView g =
                    gravityById.getOrDefault(ranked.identity(), DecisionInput.GravityView.NONE);
            double pull = pullWeight == 0D ? 0D
                    : stationPressure(g.homeDemand(), 1.0D, g.homeSupply()) * pullWeight;
            double rKm = Math.max(0D, distanceById.getOrDefault(ranked.identity(), 0D)) / 1000D;
            double attr = attractionWeight == 0D ? 0D
                    : attraction(g.destinationDemand(), rKm, epsilonKm) * attractionWeight;
            double net = pull - attr;
            adjusted.add(new RankedCandidate(ranked.identity(),
                    ranked.distanceScore(), ranked.socScore(), ranked.pluggedBonus(),
                    ranked.idleBonus(), ranked.priorityFactor(), net,
                    ranked.totalScore() + net));
        }
        adjusted.sort(RulePolicy.rankOrder());
        return new DecisionOutcome(adjusted, POLICY_ID, POLICY_VERSION);
    }

    /**
     * 运力压力（P0-3 公式）：{@code d × w / max(s, 1)}。供给 0 视同 1（max 的语义）——
     * 需求单调增、供给单调减（减到 1 为底），两条性质是构造的，测试钉住。
     */
    public static double stationPressure(double predictedDemand, double priorityWeight, double availableSupply) {
        return predictedDemand * priorityWeight / Math.max(availableSupply, 1.0D);
    }

    /** 需求引力（P0-3 公式）：{@code d / (r_km + ε)²}，r 与 ε 同为 km 口径，距离单调减。 */
    public static double attraction(double demandWeight, double distanceKm, double epsilonKm) {
        double r = Math.max(0D, distanceKm) + Math.max(0D, epsilonKm);
        return demandWeight / (r * r);
    }

    private static boolean anyGravity(DecisionInput input) {
        for (DecisionInput.CandidateState candidate : input.candidates()) {
            if (candidate.gravity() != null && !candidate.gravity().isNone()) {
                return true;
            }
        }
        return false;
    }
}
