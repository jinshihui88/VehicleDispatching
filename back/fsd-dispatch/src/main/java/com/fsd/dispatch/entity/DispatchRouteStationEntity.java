package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 线路站点顺序（对应数据库表 {@code t_dispatch_route_station}）。
 */
@Data
@TableName("t_dispatch_route_station")
public class DispatchRouteStationEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 线路ID。 */
    private Long routeId;

    /** 站点ID。 */
    private Long stationId;

    /** 顺序号。 */
    private Integer sequenceNo;
}
