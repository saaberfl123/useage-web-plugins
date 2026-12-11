package com.saber.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.saber.domain.StDevice;
import com.saber.mapper.StDeviceMapper;
import com.saber.service.StDeviceService;
import org.springframework.stereotype.Service;

/**
 * 设备 Service 实现
 *
 * @author saber
 */
@Service
public class StDeviceServiceImpl extends ServiceImpl<StDeviceMapper, StDevice> implements StDeviceService {
}
