package com.fsd.vehicle.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 车辆维护记录表（对应数据库表 {@code t_vehicle_maintenance}）。
 */
@Data
@TableName("t_vehicle_maintenance")
public class VehicleMaintenanceEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 车辆ID。 */
    private Long vehicleId;

    /** 维护类型: ROUTINE/REPAIR/INSPECTION。 */
    private String maintenanceType;

    /** 维护描述。 */
    private String description;

    /** 维护时间。 */
    private LocalDateTime maintenanceAt;

    /** 操作人。 */
    private String operatorName;

    /** 状态: PLANNED/COMPLETED。 */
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
