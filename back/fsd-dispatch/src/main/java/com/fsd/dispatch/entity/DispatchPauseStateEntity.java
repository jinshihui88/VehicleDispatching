package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 暂停派单全局开关表（V43 / P1-10）。
 * 统一控制自动派车、批量派车、紧急插队。
 */
@Data
@TableName("t_dispatch_pause_state")
public class DispatchPauseStateEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 园区ID；0 = 全局暂停档（所有园区一并暂停）。 */
    private Long parkId;

    /** 是否暂停派单（1=暂停，0=正常） */
    private Integer isPaused;

    /** 暂停原因。 */
    private String pauseReason;

    /** 暂停操作人。 */
    private String pausedBy;

    /** 暂停时间。 */
    private LocalDateTime pausedAt;

    /** 恢复时间。 */
    private LocalDateTime resumedAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;

}
