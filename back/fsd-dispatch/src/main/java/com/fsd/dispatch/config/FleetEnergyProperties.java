package com.fsd.dispatch.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 车队能量与补能判据配置。
 * 对外物理值（充电约 2h、换电约 30s）与运行时仿真节奏（{@link #chargeRatePerTick}、{@link #swapDurationTicks}）
 * 刻意不同：按物理值演示会导致车辆长期卡在充电，勿"修正"为物理值。
 */
@Data
@Component
@ConfigurationProperties(prefix = "fsd.fleet.energy")
public class FleetEnergyProperties {

    /** 地图/快照低电量展示阈值（%）。T1-b 与回补线取齐，避免出现"显示正常但在回补"的中间带。 */
    private int lowSocThreshold = 30;

    /**
     * 自动回充触发阈值（%）。SOC 低于/等于本值的 IDLE 车辆自动进入充电队列。
     * T1-b（Q1 裁"对齐 RMS"）：20 → 30，取自 §0.1 [业务] "RMS：低于 30% 自动回母港补能"。
     * 历史值 15%、20% 均低于 minAssignableSoc(30)，使 20~30% 区间的车既不可派也不回补。
     */
    private int returnToChargeThreshold = 30;

    /** 危急电量驻车阈值（%） */
    private int criticalSocThreshold = 5;

    /**
     * 最低可派单 SOC（%）。统一阈值：SOC 低于 30% 的车辆不再派新任务。
     * 历史值 25% 与 returnToChargeThreshold(15%) 之间只有 10% 余量，
     * 在长路径任务中容易耗尽电量；提升至 30% 给 10% 安全垫。
     */
    private int minAssignableSoc = 30;

    private int fullSoc = 100;

    /** 充电结束并恢复派单阈值（%） */
    private int chargeCompleteSoc = 90;

    private int chargeRatePerTick = 4;

    private int reserveSocFloor = 5;

    private int busyDrainIntervalTicks = 8;

    /** 每下降 1% SOC 的行驶米数（geo 弧长）：1800m/1% ≈ 满电 180km，取自现场车型规格，勿调小。 */
    private double busyDrainMetersPerPercent = 1800D;

    private double idleDrainProbability = 0.06D;

    private boolean pluggedStandbyNoDrain = true;

    /** 空闲时是否无单也去充电；默认 false，避免空闲车抢占有限桩位，仅低于 return-to-charge-threshold（30%）才返充。 */
    private boolean idleChargeWhenNoDemand = false;

    /** CHARGE, SWAP, or AUTO */
    private String energyRecoveryMode = "CHARGE";

    private int swapDurationTicks = 5;

    /** ALG-10: ACTIVE 充电会话的最大时长（分钟），超时由调度器强制结束以防故障桩卡死车辆；0 表示禁用（不建议生产）。 */
    private int chargingTimeoutMinutes = 240;

    /**
     * P1-2 选桩口径：基线功率（kW）下每补 1% SOC 的秒数。
     * 折算依据与仿真 bench 同源：20→90 共 70 个百分点 ≈ 2 小时 ⇒ ≈103 s/百分点；
     * 这里取 100 作基线（略乐观），按桩的 {@code max_power_kw} 与基线功率的比例缩放。
     */
    private double chargeSecondsPerPercent = 100D;

    /** P1-2 选桩口径：基线充电功率（kW），桩没有功率信息时按它计。 */
    private double baseChargingPowerKw = 60D;
}
