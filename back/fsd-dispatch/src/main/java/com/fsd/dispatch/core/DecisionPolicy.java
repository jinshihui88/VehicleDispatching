package com.fsd.dispatch.core;

import java.util.List;

/** 决策策略插槽：纯函数，入参为已解析快照，不得碰数据库、Redis、Spring 或系统时钟；晋级由调用方负责。 */
public interface DecisionPolicy {

    /** 策略标识，进决策快照（如 {@code RULE} / {@code FORECAST} / {@code JEV}）。 */
    String id();

    /** 策略版本，与 {@link #id()} 一起构成可回滚的定位键。 */
    String version();

    DecisionOutcome decide(DecisionInput input);
}
