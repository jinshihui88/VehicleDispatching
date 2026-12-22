package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 用户告警规则（对应数据库表 {@code t_user_alert_setting}）。
 */
@Data
@TableName("t_user_alert_setting")
public class UserAlertSettingEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID。 */
    private Long userId;

    /** 告警规则JSON。 */
    private String rulesJson;

    /** 更新时间。 */
    private LocalDateTime updatedAt;
}
