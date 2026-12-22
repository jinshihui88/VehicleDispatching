package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 规则变更审计（对应数据库表 {@code t_dispatch_automation_rule_audit}）。
 */
@Data
@TableName("t_dispatch_automation_rule_audit")
public class DispatchAutomationRuleAuditEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 规则ID。 */
    private Long ruleId;

    /** CREATE/UPDATE/DELETE/ENABLE/DISABLE。 */
    private String action;

    /** 操作人。 */
    private String operator;

    /** 详情。 */
    private String detail;

    /** 创建时间。 */
    private LocalDateTime createdAt;
}
