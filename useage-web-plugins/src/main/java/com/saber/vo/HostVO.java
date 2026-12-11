package com.saber.vo;

import com.saber.domain.StRecord;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 访问单条明细(按域名分)
 */
@Data
public class HostVO
{
    /** 持续时间(秒) **/
    private Long duringTime;

    /** 域名，如 www.bilibili.com */
    private String host;

}
