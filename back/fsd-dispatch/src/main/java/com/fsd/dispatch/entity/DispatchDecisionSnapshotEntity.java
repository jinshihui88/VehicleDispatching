package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 派单决策快照表（对应数据库表 {@code t_dispatch_decision_snapshot}）。
 */
@Data
@TableName("t_dispatch_decision_snapshot")
public class DispatchDecisionSnapshotEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 园区ID。 */
    private Long parkId;

    /** 调度任务ID（派单时可能尚未生成）。 */
    private Long taskId;

    /** 订单ID。 */
    private Long orderId;

    /** 订单号（便于人工核对）。 */
    private String orderNo;

    /** 命中的决策策略标识，如 RULE。 */
    private String policyId;

    /** 策略版本，用于影子对照与回滚定位。 */
    private String policyVersion;

    /** 影子策略标识，NULL=本单未跑影子。 */
    private String shadowPolicyId;

    /** 影子策略版本。 */
    private String shadowPolicyVersion;

    /** 影子策略的 top-1 车辆编码。 */
    private String shadowWinnerCode;

    /** 1=影子与在位策略 top-1 一致，0=不一致，NULL=本单未跑影子。 */
    private Integer shadowAgreed;

    /** 影子选择按在位策略标尺的分差（≥0，越小越可晋级）。 */
    private BigDecimal shadowRegret;

    /** 命中的策略档案ID，NULL 表示走 YAML 默认。 */
    private Long profileId;

    /** 档案类型 PRODUCTION/EXPERIMENT。 */
    private String profileType;

    /** 稳定分桶号 0-99。 */
    private Integer grayBucket;

    /** 0=生产侧 1=实验侧。 */
    private Integer experimentSide;

    /** 进入打分的候选车数。 */
    private Integer candidateTotal;

    /** 遥测未过期的候选车数。 */
    private Integer freshTelemetryCount;

    /** SOC 与硬条件通过的候选车数。 */
    private Integer socEligibleCount;

    /** 全链路 SOC（取-送-回桩）通过的候选车数。 */
    private Integer socChainEligibleCount;

    /** 路网可达的候选车数。 */
    private Integer reachableCount;

    /** 完成打分并有分数的候选车数。 */
    private Integer candidateEvaluated;

    /** 候选清单与分项分数（top-N，含车辆/距离/SOC/加分/总分）。 */
    private String candidatesJson;

    /** 最终选中车辆ID。 */
    private Long winnerVehicleId;

    /** 最终选中车辆编码。 */
    private String winnerVehicleCode;

    /** 选中车总分。 */
    private BigDecimal winnerScore;

    /** 次优车总分。 */
    private BigDecimal runnerUpScore;

    /** 选中与次优的分差（含并列=0）。 */
    private BigDecimal scoreGap;

    /** 与本单最优同分的候选数。 */
    private Integer tieCount;

    /** 撮合算法标识 GREEDY/HUNGARIAN。 */
    private String matchAlgorithm;

    /** 路网图版本（缓存键/节点路段计数指纹）。 */
    private String roadGraphVersion;

    /** 派单失败原因，成功为 NULL。 */
    private String failReason;

    /** 选车决策耗时（微秒）。 */
    private Long durationMicros;

    /** 决策置信度，学习/Jev 策略用。 */
    private BigDecimal confidence;

    /** 决策发生时间（业务时间，非写入时间）。 */
    private LocalDateTime generatedAt;

    /** 决策解释原文。 */
    private String remark;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;

    /** 逻辑删除标记。 */
    private Integer deleted;
}
