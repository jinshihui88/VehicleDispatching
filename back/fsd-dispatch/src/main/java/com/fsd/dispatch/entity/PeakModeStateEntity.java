package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 高峰模式状态（对应数据库表 {@code t_peak_mode_state}）。
 */
@Data
@TableName("t_peak_mode_state")
public class PeakModeStateEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 园区ID。 */
    private Long parkId;

    /** NORMAL/PEAK。 */
    private String mode;

    /** 预案模板。 */
    private String templateCode;

    /** 定时 cron。 */
    private String scheduleCron;

    /** 高峰结束 cron。 */
    private String scheduleEndCron;

    /** 上次高峰 cron 触发。 */
    private LocalDateTime lastSchedulePeakAt;

    /** 上次结束 cron 触发。 */
    private LocalDateTime lastScheduleEndAt;

    /** 启用时间。 */
    private LocalDateTime enabledAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;
}
