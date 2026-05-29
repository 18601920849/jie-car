package com.zhtransport;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.zhtransport.mapper")
public class ZhTransportApplication {

    public static void main(String[] args) {
        SpringApplication.run(ZhTransportApplication.class, args);
    }
}
