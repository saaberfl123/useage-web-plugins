package com.saber.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 条件查询记录入参（GET 查询参数绑定）
 *
 * <p>注意：用基本类型有默认值，前端不传时不会变成 null。</p>
 *
 * @author saber
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RecordQuery {

    /** 用户ID，服务端用 token 覆盖，前端传了也没用 */
    private Long userId;

    /** 设备ID */
    private Long deviceId;

    /** 开始时间 */
    private LocalDateTime startTime;

    /** 结束时间 */
    private LocalDateTime endTime;

    /** 只看时长大于多少秒的记录（预留） */
    private Integer totalTime;

    /** 域名，模糊匹配 */
    @Size(max = 255, message = "域名最长 255 个字符")
    private String host;

    /** 页码，从 1 开始；默认 1 */
    @Min(value = 1, message = "页码必须大于等于 1")
    private Long pageNum = 1L;

    /** 每页条数；默认 20，最大 200 */
    @Min(value = 1, message = "每页条数必须大于等于 1")
    @Max(value = 200, message = "每页条数不能超过 200")
    private Long pageSize = 20L;
}
