package com.fsd.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 订单表（对应数据库表 {@code t_order}）。
 */
@Data
@TableName("t_order")
public class OrderEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单号。 */
    private String orderNo;

    /** 外部订单号。 */
    private String externalOrderNo;

    /** 订单来源。 */
    private String sourceType;

    /** 业务类型。 */
    private String bizType;

    /** 所属园区ID。 */
    private Long parkId;

    /** 绑定调度线路。 */
    private Long routeId;

    /** 取货站点ID；与 pickup_lng/lat 二选一，站点退化为常用点。 */
    private Long pickupPointId;

    /** 送货站点ID；与 dropoff_lng/lat 二选一。 */
    private Long dropoffPointId;

    /** 取货点 GCJ-02 原始坐标（用户下单点的那个位置）。与 pickupPointId 二选一。 */
    private BigDecimal pickupLng;

    /** 取货点 GCJ-02 纬度。 */
    private BigDecimal pickupLat;

    /** 送货点 GCJ-02 经度（用户下单原始坐标，非吸附后）。 */
    private BigDecimal dropoffLng;

    /** 送货点 GCJ-02 纬度。 */
    private BigDecimal dropoffLat;

    /** 受理时吸附到的可派单路网节点（t_road_node.node_code）。派单只认它，不认原始坐标。 */
    private String pickupNodeCode;

    /** 送货点吸附到的可派单路网节点。 */
    private String dropoffNodeCode;

    /** 吸附距离（米）：唯一能事后回答"用户点在不在没路的地方"的证据。 */
    private BigDecimal pickupSnapMeters;

    /** 送货点吸附距离（米）。 */
    private BigDecimal dropoffSnapMeters;

    /** 优先级。 */
    private String priority;

    /** 订单状态。 */
    private String status;

    /** 关联调度任务ID。 */
    private Long dispatchTaskId;

    /** 备注。 */
    private String remark;

    /** 创建人。 */
    private String createdBy;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;

    /** 货物重量(kg) */
    private BigDecimal weight;

    /** 逻辑删除标记。 */
    private Integer deleted;
}
