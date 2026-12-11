package com.saber.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 使用时间段时长
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class HourVO
{
    /** 小时 **/
    Integer hour;

    /** 时长(秒) **/
    Long seconds;


}
