package com.saber.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * 某日概览入参
 */
@Schema(description = "某日概览入参")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DayOverviewQuery
{
    /** 用户ID，服务端用 token 覆盖 */
    private Long userId;

    /** 设备ID，不传表示全部设备 */
    private Long deviceId;

    /** 日期，必填，格式 yyyy-MM-dd */
    @NotNull(message = "日期不能为空")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate date;
}
