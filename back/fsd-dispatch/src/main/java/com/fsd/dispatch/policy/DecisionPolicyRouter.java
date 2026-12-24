package com.fsd.dispatch.policy;

import com.fsd.dispatch.config.DispatchPolicyProperties;
import com.fsd.dispatch.core.DecisionInput;
import com.fsd.dispatch.core.DecisionOutcome;
import com.fsd.dispatch.core.DecisionPolicy;
import com.fsd.dispatch.core.DecisionTrace;
import com.fsd.dispatch.core.GrayBuckets;
import com.fsd.dispatch.core.RankedCandidate;
import com.fsd.dispatch.metrics.DispatchDecisionMetrics;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 三阶段晋级路由器：OFF/SHADOW 结果始终由在位策略产出；GRAY 按订单稳定分桶（同一单重放必落同侧）；
 * PRIMARY 由挑战者接管。
 * 边界：SHADOW 只比对并记录、不改变结果；GRAY/PRIMARY 下挑战者异常即回退在位策略并计数。
 * regret 用在位策略标尺量影子选择的分差（primaryScore(shadowWinner) − primaryScore(primaryWinner) ≥ 0）。
 */
@Component
public class DecisionPolicyRouter {

    private static final Logger log = LoggerFactory.getLogger(DecisionPolicyRouter.class);

    private final DecisionPolicy incumbent;
    private final Map<String, DecisionPolicy> candidates;
    private final DispatchPolicyProperties properties;
    private final DispatchDecisionMetrics metrics;
    private final Map<String, DecisionPolicy> guarded = new ConcurrentHashMap<>();

    private volatile String overrideChallenger;
    private volatile DispatchPolicyProperties.Mode overrideMode;
    private volatile Integer overrideGrayPercent;

    public DecisionPolicyRouter(DecisionPolicy decisionPolicy,
                                List<DecisionPolicy> allPolicies,
                                DispatchPolicyProperties properties,
                                DispatchDecisionMetrics metrics) {
        this.incumbent = decisionPolicy;
        this.properties = properties;
        this.metrics = metrics;
        Map<String, DecisionPolicy> byId = new ConcurrentHashMap<>();
        for (DecisionPolicy policy : allPolicies) {
            byId.put(policy.id(), policy);
        }
        byId.putIfAbsent(incumbent.id(), incumbent);
        this.candidates = byId;
    }

    /**
     * 本单生效的策略。分桶键必须是稳定值（订单 id / 订单号），且每单只解析一次并向下传递。
     */
    public DecisionPolicy selectForOrder(String bucketKey) {
        DispatchPolicyProperties.Mode mode = effectiveMode();
        if (mode == DispatchPolicyProperties.Mode.GRAY && bucket(bucketKey) < effectiveGrayPercent()) {
            return challenger();
        }
        if (mode == DispatchPolicyProperties.Mode.PRIMARY) {
            return challenger();
        }
        metrics.recordPolicyRoute(mode.name(), incumbent.id());
        return incumbent;
    }

    /** SHADOW 阶段是否需要跑一次影子对照。GRAY/PRIMARY 下结果本身就是挑战者，不额外记影子。 */
    public boolean shadowActive() {
        return effectiveMode() == DispatchPolicyProperties.Mode.SHADOW;
    }

    /** 影子对照（仅 SHADOW）：用未包回退的挑战者本体比对并记录，避免抛错时拿在位策略结果冒充影子。 */
    public void shadowCompare(DecisionInput input, DecisionOutcome incumbentOutcome, DecisionTrace trace) {
        if (!shadowActive() || incumbentOutcome == null) {
            return;
        }
        DecisionPolicy challenger = rawChallenger();
        if (challenger == null) {
            return;
        }
        try {
            DecisionOutcome shadow = challenger.decide(input);
            boolean agreed = sameTop1(incumbentOutcome.ranked(), shadow.ranked());
            Double regret = regretOnIncumbentScale(incumbentOutcome.ranked(), shadow.ranked());
            metrics.recordShadowCompare(challenger.id(), agreed, regret);
            if (trace != null) {
                trace.setShadowPolicyId(shadow.policyId());
                trace.setShadowPolicyVersion(shadow.policyVersion());
                trace.setShadowWinnerCode(topCode(shadow.ranked()));
                trace.setShadowAgreed(agreed);
                trace.setShadowRegret(regret);
            }
        } catch (RuntimeException ex) {
            // 影子失败不得冒泡到派单：这条计数就是"影子策略在真实入参上崩了"的唯一告警面
            metrics.recordShadowFailure(challenger.id());
            log.warn("shadow policy {} failed: {}", challenger.id(), ex.toString());
        }
    }

    /** 管理端运行时切换（§2.2 回退闸门）：传 null 表示该项沿用配置文件值。 */
    public void applyOverride(DispatchPolicyProperties.Mode mode, Integer grayPercent, String challengerId) {
        this.overrideMode = mode;
        this.overrideGrayPercent = grayPercent == null ? null : Math.max(0, Math.min(100, grayPercent));
        this.overrideChallenger = challengerId == null || challengerId.isBlank() ? null : challengerId.trim().toUpperCase(java.util.Locale.ROOT);
        log.warn("decision policy stage switched at runtime: mode={} grayPercent={} challenger={}",
                effectiveMode(), effectiveGrayPercent(), effectiveChallengerId());
    }

    public void clearOverride() {
        this.overrideMode = null;
        this.overrideGrayPercent = null;
        this.overrideChallenger = null;
    }

    public DispatchPolicyProperties.Mode effectiveMode() {
        DispatchPolicyProperties.Mode override = overrideMode;
        return override != null ? override : properties.getMode();
    }

    public int effectiveGrayPercent() {
        Integer override = overrideGrayPercent;
        return override != null ? override : properties.getGrayPercent();
    }

    public String effectiveChallengerId() {
        String override = overrideChallenger;
        return override != null ? override : properties.getChallenger();
    }

    /** 已注册可路由的策略标识，管理端下拉与"这个 challenger 存不存在"的判据都读这里。 */
    public java.util.Set<String> registeredPolicyIds() {
        return java.util.Set.copyOf(candidates.keySet());
    }

    public boolean overrideActive() {
        return overrideMode != null || overrideGrayPercent != null || overrideChallenger != null;
    }

    /** 稳定分桶：同一键恒定落在同一侧，且不用随机数（§7.2 灰度重掷缺陷的根因）。实现下沉在纯函数内核。 */
    public static int bucket(String bucketKey) {
        return GrayBuckets.of(bucketKey);
    }

    private DecisionPolicy challenger() {
        DecisionPolicy policy = rawChallenger();
        if (policy == null || policy.id().equals(incumbent.id())) {
            return incumbent;
        }
        return guarded.computeIfAbsent(policy.id(), key -> withFallback(policy));
    }

    /** @return 配置的 challenger 本体；未注册时返回 null（调用方决定是回落在位策略还是什么都不做） */
    private DecisionPolicy rawChallenger() {
        String id = effectiveChallengerId();
        DecisionPolicy policy = candidates.get(id);
        if (policy == null) {
            metrics.recordPolicyFallback(id);
            log.warn("challenger policy {} is not registered, staying on {}", id, incumbent.id());
            return null;
        }
        return policy;
    }

    private DecisionPolicy withFallback(DecisionPolicy policy) {
        return new DecisionPolicy() {
            @Override
            public String id() {
                return policy.id();
            }

            @Override
            public String version() {
                return policy.version();
            }

            @Override
            public DecisionOutcome decide(DecisionInput input) {
                try {
                    DecisionOutcome outcome = policy.decide(input);
                    metrics.recordPolicyRoute(effectiveMode().name(), outcome.policyId());
                    return outcome;
                } catch (RuntimeException ex) {
                    metrics.recordPolicyFallback(policy.id());
                    log.warn("policy {} failed, falling back to {}: {}", policy.id(), incumbent.id(), ex.toString());
                    DecisionOutcome fallback = incumbent.decide(input);
                    metrics.recordPolicyRoute("FALLBACK", fallback.policyId());
                    return fallback;
                }
            }
        };
    }

    private static boolean sameTop1(List<RankedCandidate> incumbent, List<RankedCandidate> shadow) {
        Long a = topId(incumbent);
        Long b = topId(shadow);
        return a != null && a.equals(b);
    }

    /** 影子选择按在位策略打分时的分差；影子选择的车主不在位候选清单里 ⇒ 无共同标尺，返回 null 而不是 0。 */
    private static Double regretOnIncumbentScale(List<RankedCandidate> incumbent, List<RankedCandidate> shadow) {
        Long shadowWinner = topId(shadow);
        if (shadowWinner == null) {
            return null;
        }
        Double shadowScoreOnIncumbent = null;
        Double incumbentBest = null;
        for (RankedCandidate candidate : incumbent) {
            if (candidate.vehicleId() == null) {
                continue;
            }
            if (incumbentBest == null) {
                incumbentBest = candidate.totalScore();
            }
            if (candidate.vehicleId().equals(shadowWinner)) {
                shadowScoreOnIncumbent = candidate.totalScore();
            }
        }
        if (shadowScoreOnIncumbent == null || incumbentBest == null) {
            return null;
        }
        return shadowScoreOnIncumbent - incumbentBest;
    }

    private static Long topId(List<RankedCandidate> ranked) {
        return ranked == null || ranked.isEmpty() ? null : ranked.get(0).vehicleId();
    }

    private static String topCode(List<RankedCandidate> ranked) {
        return ranked == null || ranked.isEmpty() ? null : ranked.get(0).vehicleCode();
    }
}
