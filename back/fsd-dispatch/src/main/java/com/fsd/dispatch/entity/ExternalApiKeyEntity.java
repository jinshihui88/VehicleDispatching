package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 外部系统 API Key（对应数据库表 {@code t_external_api_key}）。
 */
@Data
@TableName("t_external_api_key")
public class ExternalApiKeyEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 密钥名称。 */
    private String keyName;

    /** API Key。 */
    private String apiKey;

    /** ACTIVE/DISABLED。 */
    private String status;

    /** 每分钟限流。 */
    private Integer rateLimitPerMinute;

    /** 累计调用次数。 */
    private Long totalCalls;

    /** 限流触发次数。 */
    private Long rateLimitHits;

    /** 最后使用时间。 */
    private LocalDateTime lastUsedAt;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;

    /** 逻辑删除标记（0=未删除，1=已删除）。 */
    private Integer deleted;
}
