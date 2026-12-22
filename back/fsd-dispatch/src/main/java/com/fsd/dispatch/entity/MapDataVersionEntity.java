package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 地图数据版本表（P2-6）。
 * 能追溯某次调度使用的路网版本，支持审计与回放。
 */
@Data
@TableName("t_map_data_version")
public class MapDataVersionEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属园区ID。 */
    private Long parkId;

    /** 版本编码（如 ZJF-MAP-2026Q3-v1）。 */
    private String versionCode;

    /** 版本名称（如 叠石桥试点-2026Q3）。 */
    private String versionLabel;

    /** 路网节点数量。 */
    private Integer roadNodeCount;

    /** 路网路段数量。 */
    private Integer roadSegmentCount;

    /** 站点数量。 */
    private Integer stationCount;

    /** 建筑物障碍块数量。 */
    private Integer buildingBlockCount;

    /** 发布时间。 */
    private LocalDateTime publishedAt;

    /** 发布人。 */
    private String publishedBy;

    /** 是否当前激活版本（1=是） */
    private Integer isActive;

    /** 数据指纹（SHA-256 of nodes+segments+buildings）。 */
    private String checksum;

    /** 备注。 */
    private String remark;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;


    /** 逻辑删除标记。 */
    private Integer deleted;
}
