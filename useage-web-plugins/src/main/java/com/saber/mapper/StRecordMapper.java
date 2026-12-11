package com.saber.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.saber.domain.StRecord;
import com.saber.dto.RecordQuery;
import com.saber.vo.DayOverviewVO;
import com.saber.vo.HostVO;
import com.saber.vo.HourVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 使用记录 Mapper
 *
 * @author saber
 */
@Mapper
public interface StRecordMapper extends BaseMapper<StRecord> {
    /**
     * 某段时间内(某设备)的总使用时长（秒）
     * 没有数据时返回 0
     */
    @Select("""
            SELECT ifnull(sum(diff),0) FROM
            (select\s
              LEAST(TIMESTAMPDIFF(
              second,
              start_time,
              LEAD(start_time) OVER (PARTITION BY device_id ORDER BY start_time)),60) as diff
              from st_record
              where user_id=#{userId} and start_time>=#{start} and start_time<=#{end} and deleted = 0 AND (#{deviceId} IS NULL OR device_id = #{deviceId})
            ) t
            """)
    long sumSeconds(@Param("userId") Long userId,
                    @Param("start") LocalDateTime start,
                    @Param("end") LocalDateTime end,
                    @Param("deviceId") Long deviceId);

    /**
     * 某段时间(某设备)内访问过的站点数（去重）
     */
    @Select("""
            SELECT COUNT(DISTINCT host)
            FROM st_record
            WHERE user_id = #{userId} AND deleted = 0
              AND start_time >= #{start} AND start_time < #{end} AND (#{deviceId} IS NULL OR device_id = #{deviceId})
            """)
    long countHosts(@Param("userId") Long userId,
                    @Param("start") LocalDateTime start,
                    @Param("end") LocalDateTime end,
                    @Param("deviceId") Long deviceId);

    /**
     * 某段时间(某设备)访问站点的时长排序 从高到低
     */
    @Select("""
            select host,ifnull(sum(diff),0) as duringTime from\s
              (select
                  device_id,
                  `host`,
                  start_time,
                  LEAST(timestampdiff(second,start_time,lead(start_time) over(partition by device_id order by start_time)),60) diff\s
               from st_record WHERE user_id=#{userId} and start_time>=#{start} and start_time<=#{end} and deleted = 0 AND (#{deviceId} IS NULL OR device_id = #{deviceId}))  t\s
            group by `host` order by duringTime desc;
            """)
    List<HostVO> totalTimeHosts(@Param("userId") Long userId,
                                @Param("start") LocalDateTime start,
                                @Param("end") LocalDateTime end,
                                @Param("deviceId") Long deviceId);

    /**
     * 按小时分割某天(某设备)的具体时长
     */

    @Select("""
    select HOUR(start_time) as hour,ifnull(sum(diff),0) as seconds from\s
      (select
          start_time,
          LEAST(timestampdiff(second,start_time,lead(start_time) over(partition by device_id order by start_time)),60) diff\s
       from st_record WHERE user_id=#{userId} and start_time>=#{start} and start_time<=#{end} and deleted=0 AND (#{deviceId} IS NULL OR device_id = #{deviceId})) t\s
    GROUP BY HOUR(start_time);
    """)
    List<HourVO> hourDetails(@Param("userId") Long userId,
                             @Param("start") LocalDateTime start,
                             @Param("end") LocalDateTime end,
                             @Param("deviceId") Long deviceId);

    /**
     * 按天分割某段时间(某设备)的概览时长
     */
    @Select("""
            SELECT
              DATE(start_time) AS date,
              ifnull(sum(diff), 0) AS seconds,
              COUNT(DISTINCT host) AS siteCount
            FROM
              (
                SELECT
                  device_id,
                  `host`,
                  start_time,
                  LEAST(timestampdiff(SECOND, start_time, lead(start_time) over (PARTITION BY device_id ORDER BY start_time)), 60) diff
                FROM
                  st_record
                WHERE
                  user_id = #{userId}
                  AND start_time >= #{start}
                  AND start_time <= #{end}
                  AND deleted = 0
                  AND (#{deviceId} IS NULL OR device_id = #{deviceId})
              ) t
            GROUP BY
              DATE(start_time)
            Order By
              DATE(start_time)
            """)
    List<DayOverviewVO> queryMultiDaysOverview(@Param("userId") Long userId,
                                               @Param("start") LocalDateTime start,
                                               @Param("end") LocalDateTime end,
                                               @Param("deviceId") Long deviceId);




}
