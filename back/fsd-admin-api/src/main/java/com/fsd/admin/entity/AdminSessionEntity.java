package com.fsd.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 管理后台会话表（对应数据库表 {@code t_admin_session}）。
 */
@Data
@TableName("t_admin_session")
public class AdminSessionEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 会话令牌。 */
    private String token;

    /** 用户ID。 */
    private Long userId;

    /** 过期时间。 */
    private LocalDateTime expiresAt;

    /** 创建时间。 */
    private LocalDateTime createdAt;
}
