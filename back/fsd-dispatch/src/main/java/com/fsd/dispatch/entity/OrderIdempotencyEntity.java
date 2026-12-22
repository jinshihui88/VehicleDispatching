package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 订单创建请求幂等记录（V50）。
 *
 * <p>同一 {@code idempotencyKey} 在数据库层由唯一键约束保证只成功创建一次订单；
 * 重复提交时返回首次成功的响应快照。</p>
 */
@Data
@TableName("t_order_idempotency")
public class OrderIdempotencyEntity {

    /** 幂等记录处理中：订单创建尚未提交完成。 */
    public static final String STATUS_PROCESSING = "PROCESSING";

    /** 幂等记录已完成：响应快照可安全重放。 */
    public static final String STATUS_COMPLETED = "COMPLETED";

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 客户端幂等键。 */
    private String idempotencyKey;

    /** 请求语义字段 SHA-256 指纹。 */
    private String requestHash;

    /** 园区ID。 */
    private Long parkId;

    /** 状态：PROCESSING/COMPLETED。 */
    private String status;

    /** 订单ID。 */
    private Long orderId;

    /** 调度任务ID。 */
    private Long taskId;

    /** 首次成功响应 JSON 快照。 */
    private String responseSnapshot;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;
}
