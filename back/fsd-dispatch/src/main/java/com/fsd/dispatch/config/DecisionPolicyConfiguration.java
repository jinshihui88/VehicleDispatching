package com.fsd.dispatch.config;

import com.fsd.dispatch.core.DecisionPolicy;
import com.fsd.dispatch.core.ForecastAwarePolicy;
import com.fsd.dispatch.core.RulePolicy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/** 决策策略 bean 装配点：core 层不依赖 Spring；此处注册候选 bean，实际生效策略由 {@code DecisionPolicyRouter} 决定。 */
@Configuration
public class DecisionPolicyConfiguration {

    @Bean
    @Primary
    public DecisionPolicy decisionPolicy() {
        return new RulePolicy();
    }

    /** 预测感知策略：作为 §2.2 的挑战者候选存在，默认不被选中（{@code fsd.dispatch.policy.mode=OFF}）。 */
    @Bean
    public DecisionPolicy forecastAwarePolicy() {
        return new ForecastAwarePolicy();
    }
}
