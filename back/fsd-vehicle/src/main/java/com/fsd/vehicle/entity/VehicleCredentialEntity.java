package com.fsd.vehicle.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 车端鉴权凭证（对应数据库表 {@code t_vehicle_credential}）。
 */
@Data
@TableName("t_vehicle_credential")
public class VehicleCredentialEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 车辆ID。 */
    private Long vehicleId;

    /** 车端 API Key。 */
    private String apiKey;

    /** 状态。 */
    private String status;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;
}
