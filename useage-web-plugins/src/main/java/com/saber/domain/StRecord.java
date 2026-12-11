package com.saber.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 使用记录表 st_record
 *
 * <p>一条记录 = 一次心跳：某个时刻，这台设备停在哪个网站。</p>
 * <p>时长不存这里，由相邻两条记录的 start_time 差值算出来。</p>
 *
 * @author saber
 */
@Data
@TableName("st_record")
public class StRecord {

    /** 主键，自增 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 所属用户 */
    private Long userId;

    /** 所属设备 */
    private Long deviceId;

    /** 域名，如 www.bilibili.com */
    private String host;

    /** 心跳时间点 */
    private LocalDateTime startTime;

    /** 逻辑删除：0 正常 1 删除 */
    @TableLogic
    private Integer deleted;
}
