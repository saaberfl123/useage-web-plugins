package com.saber.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 今日统计
 *
 * @author saber
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DayOverviewVO
{

    /** 今日总时长（秒） **/
    private Long seconds;

    /** 今日访问的站点数 */
    private Long siteCount;

    /** 日期，yyyy-MM-dd */
    private String date;
}