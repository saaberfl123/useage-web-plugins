package com.saber.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.saber.domain.StRecord;
import com.saber.dto.*;
import com.saber.mapper.StRecordMapper;
import com.saber.service.StRecordService;
import com.saber.vo.HostVO;
import com.saber.vo.HourVO;
import com.saber.vo.DayOverviewVO;
import org.springframework.stereotype.Service;
import java.time.*;
import java.util.List;

/**
 * 使用记录 Service 实现
 *
 * @author saber
 */
@Service
public class StRecordServiceImpl extends ServiceImpl<StRecordMapper, StRecord> implements StRecordService {

    private final StRecordMapper mapper;


    public StRecordServiceImpl(StRecordMapper mapper) {
        this.mapper = mapper;
    }


    @Override
    public void addRecord(AddRecordDto addRecordDto)
    {
        // 从 URL 里取域名，统计按域名分组；取不到就报错，不写入脏数据
        String host;
        try {
            host = java.net.URI.create(addRecordDto.getUrl()).getHost();
        } catch (Exception e) {
            host = null;
        }
        if (host == null || host.isBlank()) {
            throw new IllegalArgumentException("url 非法，无法解析域名：" + addRecordDto.getUrl());
        }
        StRecord record=new StRecord();
        record.setHost(host);
        record.setUserId(addRecordDto.getUserId());          // 身份由 token 决定，不从前端传
        record.setDeviceId(addRecordDto.getDeviceId());
        //根据时区创建LocalDateTime
        LocalDateTime time = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(addRecordDto.getTimeStamp()),
                ZoneId.of("Asia/Shanghai"));
        record.setStartTime(time);
        mapper.insert(record);
    }

    @Override
    public IPage<StRecord> queryPage(RecordQuery recordQuery) {
        LocalDateTime startTime=recordQuery.getStartTime();
        LocalDateTime endTime=recordQuery.getEndTime();
        QueryWrapper<StRecord> wrapper=new QueryWrapper<StRecord>()
                .ge(startTime!=null,"start_time",startTime)
                .le(endTime!=null,"start_time",endTime)
                .eq(recordQuery.getUserId()!=null,"user_id",recordQuery.getUserId())
                .eq(recordQuery.getDeviceId()!=null,"device_id",recordQuery.getDeviceId())
                .like(recordQuery.getHost()!=null&&!recordQuery.getHost().isBlank(),"host",recordQuery.getHost())//模糊查询 性能慢
                .orderByDesc("start_time");//分页查询必须排序

        return page(new Page<StRecord>(recordQuery.getPageNum(),recordQuery.getPageSize()),wrapper);//自带page查询方法
    }

    @Override
    public IPage<StRecord> queryRecordsByDate(RecordsByDateQuery recordsByDateQuery) {
        LocalDateTime startTime = LocalDateTime.of(recordsByDateQuery.getDate(), LocalTime.of(0, 0, 0));
        LocalDateTime endTime = LocalDateTime.of(recordsByDateQuery.getDate(), LocalTime.of(23, 59, 59));
        RecordQuery query=new RecordQuery(recordsByDateQuery.getUserId(), recordsByDateQuery.getDeviceId(),startTime,endTime,null, recordsByDateQuery.getHost(), recordsByDateQuery.getPageNum(), recordsByDateQuery.getPageSize());
        return queryPage(query);
    }

    @Override
    public List<HostVO> queryTopHostDays(TopHostNDaysQuery topHostNDaysQuery) {
        LocalDateTime startTime = LocalDateTime.of(topHostNDaysQuery.getStartDate(), LocalTime.of(0, 0, 0));
        LocalDateTime endTime = LocalDateTime.of(topHostNDaysQuery.getEndDate()==null?LocalDate.now():topHostNDaysQuery.getEndDate(),LocalTime.of(23, 59, 59));
        return mapper.totalTimeHosts(topHostNDaysQuery.getUserId(),startTime,endTime,topHostNDaysQuery.getDeviceId());
    }

    @Override
    public DayOverviewVO queryDayOverview(DayOverviewQuery dayOverviewQuery) {
        Long userId=dayOverviewQuery.getUserId();
        Long deviceId=dayOverviewQuery.getDeviceId();
        LocalDate date=dayOverviewQuery.getDate();
        LocalDateTime startTime = LocalDateTime.of(date, LocalTime.of(0, 0, 0));
        LocalDateTime endTime = LocalDateTime.of(date,LocalTime.of(23, 59, 59));
        Long totalSeconds = mapper.sumSeconds(userId, startTime, endTime,deviceId);
        Long totalCountHost = mapper.countHosts(userId,startTime,endTime,deviceId);
        return new DayOverviewVO(totalSeconds,totalCountHost,date.toString());
    }

    @Override
    public List<HourVO> queryHourDetail(Long userId, LocalDate date,Long deviceId) {
        LocalDateTime startTime = LocalDateTime.of(date, LocalTime.of(0, 0, 0));
        LocalDateTime endTime = LocalDateTime.of(date,LocalTime.of(23, 59, 59));
        return mapper.hourDetails(userId,startTime,endTime,deviceId);
    }

    @Override
    public List<DayOverviewVO> queryMultiDaysOverview(MultiDaysOverviewQuery multiDaysOverviewQuery) {
        LocalDateTime startTime = LocalDateTime.of(multiDaysOverviewQuery.getStartDate(), LocalTime.of(0, 0, 0));
        LocalDateTime endTime = LocalDateTime.of(multiDaysOverviewQuery.getEndDate()==null?LocalDate.now():multiDaysOverviewQuery.getEndDate(),LocalTime.of(23, 59, 59));
        return mapper.queryMultiDaysOverview(multiDaysOverviewQuery.getUserId(),startTime,endTime,multiDaysOverviewQuery.getDeviceId());
    }


}
