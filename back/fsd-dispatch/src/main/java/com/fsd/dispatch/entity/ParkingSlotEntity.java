package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 车位表（对应数据库表 {@code t_parking_slot}）。
 */
@Data
@TableName("t_parking_slot")
public class ParkingSlotEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属园区ID。 */
    private Long parkId;

    /** 车位编码。 */
    private String slotCode;

    /** 车位名称。 */
    private String slotName;

    /** 车位类型: STANDBY/CHARGING_ONLY。 */
    private String slotType;

    /** 车位朝向：NORTH/SOUTH/EAST/WEST/NE/NW/SE/SW */
    private String facingDirection;

    /** 进站节点编码 */
    private String entryNodeCode;

    /** 出站节点编码 */
    private String exitNodeCode;

    /** 是否阻塞主路（1=是，禁止长时间占用） */
    private Integer blockingMainRoad;

    /** 园区坐标X。 */
    private BigDecimal coordX;

    /** 园区坐标Y。 */
    private BigDecimal coordY;

    /** GCJ-02 经度。 */
    private BigDecimal coordLng;

    /** GCJ-02 纬度。 */
    private BigDecimal coordLat;

    /** 状态: FREE/OCCUPIED/RESERVED/CHARGING/FAULT。 */
    private String status;

    /** 当前占用车辆ID。 */
    private Long occupiedVehicleId;

    /** 排序。 */
    private Integer sortOrder;

    /** 备注。 */
    private String remark;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;


    /** 逻辑删除标记。 */
    private Integer deleted;
}
