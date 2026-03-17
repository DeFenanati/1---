package com.petplatform;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 城市宠物服务生态平台 - 启动类
 */
@SpringBootApplication
@MapperScan("com.petplatform.mapper")
@EnableScheduling
public class PetPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(PetPlatformApplication.class, args);
        System.out.println("===========================================");
        System.out.println("  城市宠物服务生态平台启动成功！");
        System.out.println("  接口文档: http://localhost:8080/doc.html");
        System.out.println("===========================================");
    }
}
