package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 策略变更日志（对应数据库表 {@code t_dispatch_strategy_change_log}）。
 */
@Data
@TableName("t_dispatch_strategy_change_log")
public class DispatchStrategyChangeLogEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 策略ID。 */
    private Long profileId;

    /** 策略名称。 */
    private String profileName;

    /** CREATE/UPDATE/ACTIVATE/DEACTIVATE。 */
    private String changeType;

    /** 操作人。 */
    private String operatorName;

    /** 变更摘要。 */
    private String changeSummary;

    /** 创建时间。 */
    private LocalDateTime createdAt;
}
