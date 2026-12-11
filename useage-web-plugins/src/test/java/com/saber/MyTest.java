package com.saber;

import com.saber.controller.StRecordController;
import com.saber.dto.AddRecordDto;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;

@Disabled
@SpringBootTest
public class MyTest
{

    @Autowired
    StRecordController controller;

    @Test
    public void test01()
    {
        AddRecordDto dto=new AddRecordDto(8L,"https://www.baidu.com/",System.currentTimeMillis(),2L);
        controller.addRecord(dto,"");
    }





}
