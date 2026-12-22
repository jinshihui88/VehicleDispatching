package com.fsd.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 管理后台用户实体，对应数据库表 {@code t_admin_user}。
 *
 * <p>包含登录账号、密码哈希、TOTP 双因素认证配置、角色与账号状态等字段；
 * 管理端登录认证与权限校验依赖该实体（角色取值见 {@code AdminRole}）。
 */
@Data
@TableName("t_admin_user")
public class AdminUserEntity {

    /** 主键 ID，数据库自增。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 登录用户名，全表唯一。 */
    private String username;

    /** 密码哈希（BCrypt 算法）。 */
    private String passwordHash;

    /** TOTP 双因素认证密钥，经字段加密后存储；未绑定 TOTP 时为空。 */
    private String totpSecret;

    /** 是否启用 TOTP 双因素认证：0=未启用，1=已启用。 */
    private Integer totpEnabled;

    /** 显示名称。 */
    private String displayName;

    /** 角色：VIEWER（观察员）/ OPERATOR（调度员）/ ADMIN（系统管理员）。 */
    private String role;

    /** 账号状态：ACTIVE（正常）/ DISABLED（禁用）。 */
    private String status;

    /** 最后登录时间，从未登录时为空。 */
    private LocalDateTime lastLoginAt;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;

    /** 逻辑删除标记：0=未删除，1=已删除。 */
    private Integer deleted;
}
