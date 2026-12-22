package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 路网节点表（对应数据库表 {@code t_road_node}）。
 */
@Data
@TableName("t_road_node")
public class RoadNodeEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属园区ID。 */
    private Long parkId;

    /** 路网节点编码。 */
    private String nodeCode;

    /** 园区坐标X。 */
    private BigDecimal coordX;

    /** 园区坐标Y。 */
    private BigDecimal coordY;

    /** 真实 GPS 经度（GCJ-02）。Phase 2 路网校准新增，Phase 4 起 edgeCost 使用此字段计算 haversine 距离。 */
    private BigDecimal coordLng;

    /** 真实 GPS 纬度（GCJ-02）。 */
    private BigDecimal coordLat;

    /** 状态: ACTIVE/DISABLED。 */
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
