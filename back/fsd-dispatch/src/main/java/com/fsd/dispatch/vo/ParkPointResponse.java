package com.fsd.dispatch.vo;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ParkPointResponse {

    private String code;

    private BigDecimal x;

    private BigDecimal y;

    private BigDecimal longitude;

    private BigDecimal latitude;

    /**
     * 只有从 {@code t_parking_slot} 来的点才填（车位类型 STANDBY / CHARGING_ONLY）；
     * 站点、充电点等其它来源留 null，前端据此决定画不画车位层。
     */
    private String slotType;

    /** 车位状态（FREE / RESERVED / OCCUPIED / …），同上：非车位点为 null。 */
    private String status;

    /** 占位车辆 id（空位为 null）；仅带 id 不带车号，避免车位层每次加载多打一次 join。 */
    private Long occupiedVehicleId;
}
