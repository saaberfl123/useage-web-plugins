package com.saber.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.saber.domain.Message;
import com.saber.domain.StDevice;
import com.saber.service.StDeviceService;
import com.saber.service.StUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 设备控制器
 */
@RestController
@RequestMapping("/api")
public class StDeviceController
{
    private final StDeviceService deviceService;
    private final StUserService userService;

    @Autowired
    public StDeviceController(StDeviceService deviceService, StUserService userService) {
        this.deviceService = deviceService;
        this.userService = userService;
    }

    @GetMapping("/queryDeviceByToken")
    public ResponseEntity<Message> queryDeviceByToken(@RequestHeader(value = "X-Token",required = false) String token)
    {
        Long userId=userService.getUserIdByToken(token);
        List<StDevice> devices = deviceService.list(new QueryWrapper<StDevice>().eq("user_id", userId));
        return ResponseEntity.ok(new Message(200,"查询成功",devices));
    }

}
