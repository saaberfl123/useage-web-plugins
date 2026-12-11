package com.saber;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.saber.mapper")
public class ScreenTimeApps
{
    public static void main(String[] args) {
        SpringApplication.run(ScreenTimeApps.class,args);
    }
}
