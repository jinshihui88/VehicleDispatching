package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 园区表（对应数据库表 {@code t_park}）。
 */
@Data
@TableName("t_park")
public class ParkEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 园区编码。 */
    private String parkCode;

    /** 园区名称。 */
    private String parkName;

    /** 地图宽度(px)。 */
    private Integer mapWidth;

    /** 地图高度(px)。 */
    private Integer mapHeight;

    /** 最小缩放。 */
    private Integer minZoom;

    /** 最大缩放。 */
    private Integer maxZoom;

    /** 仿真车速(px/s)。 */
    private BigDecimal vehicleSpeedPxPerSecond;

    /** 地图中心经度 GCJ-02。 */
    private BigDecimal centerLng;

    /** 地图中心纬度 GCJ-02。 */
    private BigDecimal centerLat;

    /** 阶段七 7.3：坐标转换锚点经度（GCJ-02），用于 schematic↔GPS 转换。 */
    private BigDecimal anchorLng;

    /** 阶段七 7.3：坐标转换锚点纬度（GCJ-02）。 */
    private BigDecimal anchorLat;

    /** 阶段七 7.3：园区真实宽度（米）。 */
    private BigDecimal parkWidthMeters;

    /** 阶段七 7.3：园区真实高度（米）。 */
    private BigDecimal parkHeightMeters;

    /** 阶段七 7.3：场景编码（如 ZJF_DIESHIQIAO_PILOT）。 */
    private String scenarioCode;

    /** 地图提供商: AMAP 等。 */
    private String mapProvider;

    /** 状态: ACTIVE/INACTIVE。 */
    private String status;

    /** 是否默认园区。 */
    private Integer defaultFlag;

    /** 备注。 */
    private String remark;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;


    /** 逻辑删除标记。 */
    private Integer deleted;
}
