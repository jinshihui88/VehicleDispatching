package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import java.time.LocalTime;
import lombok.Data;

/**
 * 调度线路（对应数据库表 {@code t_dispatch_route}）。
 */
@Data
@TableName("t_dispatch_route")
public class DispatchRouteEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 园区ID。 */
    private Long parkId;

    /** 线路编码。 */
    private String routeCode;

    /** 线路名称。 */
    private String routeName;

    /** ACTIVE/INACTIVE。 */
    private String status;

    /** 运营开始。 */
    private LocalTime serviceStartTime;

    /** 运营结束。 */
    private LocalTime serviceEndTime;

    /** 所需车型。 */
    private String requiredVehicleType;

    /** 最大并发任务数。 */
    private Integer maxConcurrentTasks;

    /** 备注。 */
    private String remark;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;

    /** 逻辑删除标记（0=未删除，1=已删除）。 */
    private Integer deleted;
}
