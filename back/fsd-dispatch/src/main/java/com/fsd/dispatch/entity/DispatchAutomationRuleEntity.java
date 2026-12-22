package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * IF-THEN自动化规则（对应数据库表 {@code t_dispatch_automation_rule}）。
 */
@Data
@TableName("t_dispatch_automation_rule")
public class DispatchAutomationRuleEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 园区ID。 */
    private Long parkId;

    /** 规则名称。 */
    private String ruleName;

    /** 条件类型。 */
    private String conditionType;

    /** 条件值。 */
    private String conditionValue;

    /** 动作类型。 */
    private String actionType;

    /** 动作参数。 */
    private String actionParamsJson;

    /** 是否启用。 */
    private Integer enabled;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;

    /** 逻辑删除标记（0=未删除，1=已删除）。 */
    private Integer deleted;
}
