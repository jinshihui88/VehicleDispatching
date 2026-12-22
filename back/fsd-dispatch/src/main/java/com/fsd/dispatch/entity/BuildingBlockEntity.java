package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 建筑物与障碍物 Polygon 表（V43 / P0-4.2）。
 * 替换 PilotForbiddenZones.BUILDING_BLOCKS 固定近似矩形，
 * 支持真实几何、来源追溯、版本管理、按车辆宽度/朝向膨胀。
 */
@Data
@TableName("t_building_block")
public class BuildingBlockEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属园区ID。 */
    private Long parkId;

    /** 建筑/障碍物编码（园区内唯一）。 */
    private String blockCode;

    /** 建筑/障碍物名称。 */
    private String blockName;

    /** 类型：BUILDING/WALL/RIVER/GREENBELT/CONSTRUCTION/PARKING_OBSTACLE/GATEHOUSE */
    private String blockType;

    /** Polygon GeoJSON（GCJ-02 坐标系，外环逆时针） */
    private String polygonGeojson;

    /** 中心经度（GCJ-02，便于查询）。 */
    private BigDecimal centroidLng;

    /** 中心纬度（GCJ-02，便于查询）。 */
    private BigDecimal centroidLat;

    /** 数据来源：OSM/MANUAL/SURVEY/AERIAL */
    private String source;

    /** 关联地图数据版本ID（t_map_data_version.id）。 */
    private Long mapVersionId;

    /** 生效起始时间（NULL=永久）。 */
    private LocalDateTime validFrom;

    /** 生效结束时间（NULL=永久有效）。 */
    private LocalDateTime validUntil;

    /** 是否硬禁行（1=车辆包络不得进入；0=仅警告） */
    private Integer isHardForbidden;

    /** 默认膨胀缓冲（米），按车辆宽度/朝向额外膨胀 */
    private BigDecimal defaultExpansionBufferMeters;

    /** 建筑物高度（米），用于限高检查 */
    private BigDecimal heightMeters;

    /** 关联门禁编码（block_type=GATEHOUSE 时）。 */
    private String gateCode;

    /** 状态：ACTIVE/DEPRECATED/SUPERSEDED。 */
    private String status;

    /** 备注。 */
    private String remark;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;


    /** 逻辑删除标记。 */
    private Integer deleted;
}
