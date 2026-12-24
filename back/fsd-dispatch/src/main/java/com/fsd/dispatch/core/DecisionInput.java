package com.fsd.dispatch.core;

import java.util.List;

/** 策略入参：一单决策所需全部外部事实，由调用方在热路径一次性解析；策略内不得再查配置或路网。 */
public record DecisionInput(String orderPriority,
                            boolean peakMode,
                            double peakDistanceFactor,
                            DecisionWeights weights,
                            List<CandidateState> candidates) {

    /**
     * soc 缺失按满电传入；roadDistanceMetres 为含 geo 混合的路网距离（米）；
     * pluggedFullStandby 需插电+STANDBY+满电同时成立；idleMinutes≤0 不奖励；
     * forecastPressure 为调用方解析的 0..1 预测压力（未接线恒 0）；gravity 缺省 {@link GravityView#NONE}。
     */
    public record CandidateState(RankedCandidateIdentity identity,
                                 int soc,
                                 double roadDistanceMetres,
                                 boolean pluggedFullStandby,
                                 long idleMinutes,
                                 double forecastPressure,
                                 GravityView gravity) {

        /** 无预测项的构造（§2.1 实现 A 的等价迁移、SHADOW 接线前的热路径都用这条），forecastPressure 恒为 0。 */
        public CandidateState(RankedCandidateIdentity identity,
                              int soc, double roadDistanceMetres,
                              boolean pluggedFullStandby, long idleMinutes) {
            this(identity, soc, roadDistanceMetres, pluggedFullStandby, idleMinutes, 0D);
        }

        /** 压力项构造（FORECAST 路径），gravity 缺省 NONE。 */
        public CandidateState(RankedCandidateIdentity identity,
                              int soc, double roadDistanceMetres,
                              boolean pluggedFullStandby, long idleMinutes, double forecastPressure) {
            this(identity, soc, roadDistanceMetres, pluggedFullStandby, idleMinutes, forecastPressure, GravityView.NONE);
        }
    }

    /**
     * 引力/运力压力视图（P0-3）：候选车所属站区的在窗需求与空闲供给 + 本单卸货站区的在窗需求。
     * 三项全 0（{@link #NONE}）时引力项恒 0，{@code GravityPolicy} 逐位退回 RULE —— 构造保证的失败回退，
     * 预测/计数缺失在调用方就退化为 NONE，策略层不需要 try/catch。
     */
    public record GravityView(double homeDemand, double homeSupply, double destinationDemand) {

        public static final GravityView NONE = new GravityView(0D, 0D, 0D);

        public boolean isNone() {
            return homeDemand == 0D && homeSupply == 0D && destinationDemand == 0D;
        }
    }

    /** 候选车的身份标识，避免策略层依赖 ORM 实体。 */
    public record RankedCandidateIdentity(Long vehicleId, String vehicleCode) {
    }
}
