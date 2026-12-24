package com.fsd.dispatch.service;

import com.fsd.dispatch.config.DispatchScoringProperties;
import com.fsd.dispatch.config.FleetEnergyProperties;

public interface DispatchStrategyRuntimeService {

    /** 解析一单的策略（能量 + 打分 + 档案）：灰度判定只在此处一次，调用方须按业务单元解析并向下传递，避免混用实验/生产配置。 */
    AssignStrategy strategyForAssign(Long parkId, String bucketKey);

    void refreshCache();

    /**
     * @param productionSide true 表示落在对照（生产）侧，false 表示命中 EXPERIMENT 灰度桶
     */
    record AssignStrategy(FleetEnergyProperties energy,
                          DispatchScoringProperties scoring,
                          Long profileId,
                          String profileType,
                          Integer grayPercent,
                          int bucket,
                          boolean productionSide) {
    }
}
