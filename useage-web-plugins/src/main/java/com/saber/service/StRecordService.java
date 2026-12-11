package com.saber.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.saber.domain.StRecord;
import com.saber.domain.StUser;
import com.saber.dto.*;
import com.saber.vo.HostVO;
import com.saber.vo.HourVO;
import com.saber.vo.DayOverviewVO;

import java.time.LocalDate;
import java.util.List;

/**
 * 使用记录 Service
 *
 * @author saber
 */
public interface StRecordService extends IService<StRecord> {

    /** 新增记录信息 **/
    public void addRecord(AddRecordDto addRecordDto);

    /** 根据条件通用分页查信息 **/
    public IPage<StRecord> queryPage(RecordQuery recordQuery);

    /** 查询某用户某日某设备记录信息 **/
    public IPage<StRecord> queryRecordsByDate(RecordsByDateQuery recordQuery);

    /** 查询某段时间访问排行榜前(从高到低) **/
    public List<HostVO> queryTopHostDays(TopHostNDaysQuery topHostPerDaysQuery);

    /** 查询某用户某日某设备概览信息 总秒数/访问的总站点 **/
    public DayOverviewVO queryDayOverview(DayOverviewQuery dayOverviewQuery);

    /** 查询某日使用时间段时长 **/
    public List<HourVO> queryHourDetail(Long userId, LocalDate date,Long deviceId);

    /** 查询用户某时间段(按日)的使用概览信息 **/
    public List<DayOverviewVO> queryMultiDaysOverview(MultiDaysOverviewQuery multiDaysOverviewQuery);






}
