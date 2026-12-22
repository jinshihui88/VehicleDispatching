package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 充电桩表（对应数据库表 {@code t_charging_pile}）。
 */
@Data
@TableName("t_charging_pile")
public class ChargingPileEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属园区ID。 */
    private Long parkId;

    /** 充电桩编码。 */
    private String pileCode;

    /** 充电桩名称。 */
    private String pileName;

    /** 绑定车位ID。 */
    private Long parkingSlotId;

    /** 状态: FREE/OCCUPIED/RESERVED/CHARGING/FAULT。 */
    private String status;

    /** 当前占用车辆ID。 */
    private Long occupiedVehicleId;

    /** 额定功率(kW)。 */
    private BigDecimal maxPowerKw;

    /** 进站点（充电区入口道路节点编码） */
    private String entryNodeCode;

    /** 出站点（充电区出口道路节点编码；与 entry 不同则需单向循环） */
    private String exitNodeCode;

    /** 充电枪类型：CCS2/GB_T_DC/CHAOJI/AC_GENERIC/WIRELESS */
    private String plugType;

    /** 预约状态：FREE/RESERVED/CHARGING/FAULT */
    private String reservationState;

    /** 预计释放时间（用于调度成本与排队估算） */
    private java.time.LocalDateTime estimatedReleaseAt;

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
