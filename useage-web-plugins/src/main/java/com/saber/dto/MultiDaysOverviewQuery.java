package com.saber.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * 某时间段概览入参
 */
@Schema(description = "某日概览入参")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MultiDaysOverviewQuery
{
    /** 用户ID，服务端用 token 覆盖 */
    private Long userId;

    /** 设备ID，不传表示全部设备 */
    private Long deviceId;

    /** 开始日期，必填，格式 yyyy-MM-dd */
    @Schema(description = "开始日期")
    @NotNull(message = "开始日期不能为空")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    /** 结束日期，格式 yyyy-MM-dd */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(description = "结束日期")
    @NotNull(message = "结束日期不能为空")
    private LocalDate endDate;
}
