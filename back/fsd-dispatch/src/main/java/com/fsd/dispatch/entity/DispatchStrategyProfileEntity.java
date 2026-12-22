package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 派车策略配置（对应数据库表 {@code t_dispatch_strategy_profile}）。
 */
@Data
@TableName("t_dispatch_strategy_profile")
public class DispatchStrategyProfileEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 策略名称。 */
    private String profileName;

    /** PRODUCTION/EXPERIMENT。 */
    private String profileType;

    /** 是否当前生效。 */
    private Integer activeFlag;

    /** 灰度流量百分比 0-100。 */
    private Integer grayPercent;

    /** 适用园区，空表示全局。 */
    private Long parkId;

    /** 距离权重。 */
    private BigDecimal weightDistance;

    /** 电量惩罚权重。 */
    private BigDecimal weightSocMargin;

    /** 插枪待命奖励。 */
    private BigDecimal weightPluggedStandbyBonus;

    /** 最低可派 SOC。 */
    private Integer minAssignableSoc;

    /** 满电 SOC。 */
    private Integer fullSoc;

    /** CHARGE/SWAP/AUTO。 */
    private String energyRecoveryMode;

    /** 备注。 */
    private String remark;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;


    /** 逻辑删除标记（0=未删除，1=已删除）。 */
    private Integer deleted;
}
