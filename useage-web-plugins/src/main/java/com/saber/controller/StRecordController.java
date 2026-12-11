package com.saber.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.saber.domain.Message;
import com.saber.domain.StRecord;
import com.saber.dto.AddRecordDto;
import com.saber.dto.MultiDaysOverviewQuery;
import com.saber.dto.RecordsByDateQuery;
import com.saber.dto.TopHostNDaysQuery;
import com.saber.service.StRecordService;
import com.saber.service.StUserService;
import com.saber.vo.DayOverviewVO;
import com.saber.vo.HostVO;
import com.saber.vo.HourVO;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 使用记录访问控制器
 */
@Validated
@RestController
@RequestMapping("/api")
public class StRecordController
{
    private final StRecordService recordService;
    private final StUserService userService;

    @Autowired
    public StRecordController(StRecordService recordService, StUserService userService) {
        this.recordService = recordService;
        this.userService = userService;
    }

    /**
     * 上报记录信息
     */
    @PostMapping("/addRecord")
    public ResponseEntity<Message> addRecord(@RequestBody @Valid AddRecordDto dto, @RequestHeader(value = "X-Token", required = false) String token)
    {
        Long userId=userService.getUserIdByToken(token);
        dto.setUserId(userId);
        recordService.addRecord(dto);
        return ResponseEntity.ok(new Message(200,"上报成功",null));
    }

    /**
     * 查询某时间段概览信息
     */
    @GetMapping("/queryMultiDaysOverview")
    public ResponseEntity<Message> queryMultiDaysOverview(@Valid MultiDaysOverviewQuery query, @RequestHeader(value = "X-Token", required = false) String token)
    {
        Long userId=userService.getUserIdByToken(token);
        query.setUserId(userId);
        List<DayOverviewVO> dayOverviewVOS = recordService.queryMultiDaysOverview(query);
        if(dayOverviewVOS.isEmpty())return ResponseEntity.ok(new Message(200,"还没有记录呢",List.of()));
        return ResponseEntity.ok(new Message(200,"概览查询成功",dayOverviewVOS));
    }

    /**
     * 查询某日时间段分布
     */
    @GetMapping("/queryHourDetail")
    public ResponseEntity<Message> queryHourDetail(@RequestHeader(value = "X-Token", required = false) String token,
                                                  @Parameter(description = "设备Id") Long deviceId,
                                                  @Parameter(description = "时间")@NotNull LocalDate date)
    {
        Long userId=userService.getUserIdByToken(token);
        List<HourVO> hourVOS = recordService.queryHourDetail(userId, date, deviceId);
        if(hourVOS.isEmpty())return ResponseEntity.ok(new Message(200,"还没有记录呢",List.of()));
        return ResponseEntity.ok(new Message(200,"小时查询成功",hourVOS));
    }

    /**
     * 站点排行榜
     */
    @GetMapping("/queryTopHostDays")
    public ResponseEntity<Message> queryTopHostDays(@Valid TopHostNDaysQuery topHostNDaysQuery, @RequestHeader(value = "X-Token", required = false) String token)
    {
        Long userId=userService.getUserIdByToken(token);
        topHostNDaysQuery.setUserId(userId);
        List<HostVO> hostVOS = recordService.queryTopHostDays(topHostNDaysQuery);
        return ResponseEntity.ok(new Message(200,"排行榜查询成功",hostVOS));
    }

    /**
     * 查询上报信息
     */
    @GetMapping("/queryRecordsByDate")
    public ResponseEntity<Message> queryRecordsByDate(@Valid RecordsByDateQuery recordsByDateQuery, @RequestHeader(value = "X-Token", required = false) String token)
    {
        Long userId=userService.getUserIdByToken(token);
        recordsByDateQuery.setUserId(userId);
        IPage<StRecord> page = recordService.queryRecordsByDate(recordsByDateQuery);
        return ResponseEntity.ok(new Message(200,"记录查询成功",page));
    }











}
