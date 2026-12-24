package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/** 交通管制暂停区：MySQL 为真相表，Redis 仅作带 TTL 缓存；矩形按左下角+右上角存园区坐标系，不做换算。 */
@Data
@TableName("t_traffic_pause_zone")
public class TrafficPauseZoneEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 园区ID（NULL 归一化为 0）。 */
    private Long parkId;

    /** 矩形左下角 X。 */
    private Double minX;

    /** 矩形左下角 Y。 */
    private Double minY;

    /** 矩形右上角 X。 */
    private Double maxX;

    /** 矩形右上角 Y。 */
    private Double maxY;

    /** 管制区标签。 */
    private String label;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;
}
