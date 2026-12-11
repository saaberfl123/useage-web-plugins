package com.saber.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 插入记录Dto
 * 前端只传 url + 时间戳 + 设备id
 */
@Data
@AllArgsConstructor
@Schema(description = "插入记录dto")
public class AddRecordDto
{
    @Schema(description = "用户Id,从token取")
    Long userId;

    @Schema(description = "访问的url",examples = "www.baidu.com")
    @NotBlank
    String url;

    @Schema(description = "时间戳")
    @NotNull
    Long timeStamp;

    @Schema(description = "设备Id",examples = "1")
    @NotNull
    Long deviceId;

}
