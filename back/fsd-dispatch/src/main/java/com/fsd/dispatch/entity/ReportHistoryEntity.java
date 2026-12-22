package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 报表历史记录（对应数据库表 {@code t_report_history}）。
 */
@Data
@TableName("t_report_history")
public class ReportHistoryEntity {

    /** 主键 ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** PDF / CSV。 */
    private String reportType;

    /** 文件名/报表名称。 */
    private String reportName;

    /** CSV dataset 类型。 */
    private String dataset;

    /** 时间周期。 */
    private String period;

    /** PDF 日报日期。 */
    private LocalDate date;

    /** 园区 ID。 */
    private Long parkId;

    /** 文件大小。 */
    private Long fileSizeBytes;

    /** 生成人。 */
    private String generatedBy;

    /** 生成时间。 */
    private LocalDateTime generatedAt;
}
