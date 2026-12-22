package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 换电柜（对应数据库表 {@code t_battery_swap_cabinet}）。
 */
@Data
@TableName("t_battery_swap_cabinet")
public class BatterySwapCabinetEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 园区ID。 */
    private Long parkId;

    /** 换电柜编码。 */
    private String cabinetCode;

    /** 换电柜名称。 */
    private String cabinetName;

    /** X坐标。 */
    private BigDecimal coordX;

    /** Y坐标。 */
    private BigDecimal coordY;

    /** 槽位数。 */
    private Integer slotCount;

    /** ACTIVE/INACTIVE。 */
    private String status;

    /** 备注。 */
    private String remark;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;

    /** 逻辑删除标记（0=未删除，1=已删除）。 */
    private Integer deleted;
}
