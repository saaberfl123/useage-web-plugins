package com.saber.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * 按日期查询记录入参（GET 查询参数绑定）
 *
 * @author saber
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecordsByDateQuery {

    /** 用户ID，服务端用 token 覆盖 */
    private Long userId;

    /** 设备ID，不传表示全部设备 */
    private Long deviceId;

    /** 日期，必填，格式 yyyy-MM-dd */
    @NotNull(message = "日期不能为空")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate date;

    /** 只看时长大于多少秒的记录（预留） */
    private Integer totalTime;

    /** 域名，模糊匹配 */
    @Size(max = 255, message = "域名最长 255 个字符")
    private String host;

    /** 页码，默认 1 */
    @Min(value = 1, message = "页码必须大于等于 1")
    private Long pageNum = 1L;

    /** 每页条数，默认 20，最大 200 */
    @Min(value = 1, message = "每页条数必须大于等于 1")
    @Max(value = 200, message = "每页条数不能超过 200")
    private Long pageSize = 20L;
}
