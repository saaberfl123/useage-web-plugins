package com.saber.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "获取前N日top30排行")
public class TopHostNDaysQuery
{
    @Schema(description = "用户Id,从token取")
    private Long userId;

    @Schema(description = "设备Id,不填默认查所有设备")
    private Long deviceId;

    /** 开始日期，必填，格式 yyyy-MM-dd */
    @Schema(description = "开始日期")
    @NotNull(message = "开始日期不能为空")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    /** 结束日期 格式 yyyy-MM-dd */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(description = "结束日期")
    @NotNull(message = "结束日期不能为空")
    private LocalDate endDate;
}
