package com.fsd.dispatch.core;

/** 单个候选车的分项打分（纯数据，不持有 ORM 实体）：保留分项以支撑快照解释与影子对照。 */
public record RankedCandidate(DecisionInput.RankedCandidateIdentity identity,
                              double distanceScore,
                              double socScore,
                              double pluggedBonus,
                              double idleBonus,
                              double priorityFactor,
                              double forecastPenalty,
                              double totalScore) {

    /** 无预测项的构造（规则策略、§7.3 快照写入、既有测试都用这条），forecastPenalty 恒为 0。 */
    public RankedCandidate(DecisionInput.RankedCandidateIdentity identity,
                           double distanceScore, double socScore, double pluggedBonus,
                           double idleBonus, double priorityFactor, double totalScore) {
        this(identity, distanceScore, socScore, pluggedBonus, idleBonus, priorityFactor, 0D, totalScore);
    }

    public RankedCandidate(Long vehicleId, String vehicleCode,
                           double distanceScore, double socScore, double pluggedBonus,
                           double idleBonus, double priorityFactor, double totalScore) {
        this(new DecisionInput.RankedCandidateIdentity(vehicleId, vehicleCode),
                distanceScore, socScore, pluggedBonus, idleBonus, priorityFactor, 0D, totalScore);
    }

    public Long vehicleId() {
        return identity == null ? null : identity.vehicleId();
    }

    public String vehicleCode() {
        return identity == null ? null : identity.vehicleCode();
    }
}
