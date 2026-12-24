package com.fsd.dispatch.core;

import java.util.List;

/** 策略输出：按总分升序的候选清单（空表示无可用候选）；policyId/Version 进决策快照。 */
public record DecisionOutcome(List<RankedCandidate> ranked, String policyId, String policyVersion) {

    public DecisionOutcome {
        ranked = ranked == null ? List.of() : List.copyOf(ranked);
    }

    public boolean isEmpty() {
        return ranked.isEmpty();
    }
}
