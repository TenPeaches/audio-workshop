package com.audio.workshop;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 音频工坊主启动类
 * 
 * @author AudioWorkshop
 */
@SpringBootApplication
@MapperScan("com.audio.workshop.mapper") //指定MyBatis映射器的扫描路径
public class AudioWorkshopApplication {

    public static void main(String[] args) {
        SpringApplication.run(AudioWorkshopApplication.class, args);
        System.out.println("=================================");
        System.out.println("音频工坊启动成功！");
        System.out.println("访问地址: http://localhost:8080");
        System.out.println("=================================");
    }
}
