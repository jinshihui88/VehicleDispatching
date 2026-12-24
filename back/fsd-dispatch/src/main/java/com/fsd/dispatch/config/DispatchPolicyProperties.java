package com.fsd.dispatch.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 决策策略晋级开关：OFF（不计算）/ SHADOW（仅记录一致率与 regret）/ GRAY（按稳定分桶放量）/ PRIMARY（接管）。
 * mode 与 grayPercent 支持管理端运行期覆盖（{@code DecisionPolicyRouter} volatile 字段），一分钟内可回退。
 */
@Component
@ConfigurationProperties(prefix = "fsd.dispatch.policy")
public class DispatchPolicyProperties {

    /** 晋级阶段，见类注释。 */
    public enum Mode {
        OFF, SHADOW, GRAY, PRIMARY
    }

    private Mode mode = Mode.OFF;

    /** 挑战者策略标识，取自 {@code DecisionPolicy.id()}（如 {@code FORECAST}）。 */
    private String challenger = "FORECAST";

    /** GRAY 阶段交给挑战者的桶占比 0-100，分桶键为订单稳定标识。 */
    private int grayPercent = 0;

    /** 批量撮合入口总开关（§2.3）：关闭时待派池仍逐单走贪心链路。 */
    private boolean batchEnabled = false;

    /** 批量撮合算法：{@code HUNGARIAN} 或 {@code GREEDY}（后者是 fallback，求解器异常时也自动降级到它）。 */
    private String batchAlgorithm = "HUNGARIAN";

    /** 单次撮合最多处理多少单，防止待派池积压时一次 tick 把热路径时延顶起来。 */
    private int batchMaxPoolSize = 20;

    public Mode getMode() {
        return mode;
    }

    public void setMode(Mode mode) {
        this.mode = mode == null ? Mode.OFF : mode;
    }

    public String getChallenger() {
        return challenger;
    }

    public void setChallenger(String challenger) {
        this.challenger = challenger == null || challenger.isBlank() ? "FORECAST" : challenger.trim().toUpperCase(java.util.Locale.ROOT);
    }

    public int getGrayPercent() {
        return grayPercent;
    }

    public void setGrayPercent(int grayPercent) {
        this.grayPercent = Math.max(0, Math.min(100, grayPercent));
    }

    public boolean isBatchEnabled() {
        return batchEnabled;
    }

    public void setBatchEnabled(boolean batchEnabled) {
        this.batchEnabled = batchEnabled;
    }

    public String getBatchAlgorithm() {
        return batchAlgorithm;
    }

    public void setBatchAlgorithm(String batchAlgorithm) {
        this.batchAlgorithm = batchAlgorithm == null || batchAlgorithm.isBlank()
                ? "HUNGARIAN" : batchAlgorithm.trim().toUpperCase(java.util.Locale.ROOT);
    }

    public int getBatchMaxPoolSize() {
        return batchMaxPoolSize;
    }

    public void setBatchMaxPoolSize(int batchMaxPoolSize) {
        this.batchMaxPoolSize = Math.max(1, batchMaxPoolSize);
    }
}
