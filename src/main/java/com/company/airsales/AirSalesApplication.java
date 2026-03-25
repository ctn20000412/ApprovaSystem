package com.company.airsales;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.company.airsales.mapper")
public class AirSalesApplication {

    public static void main(String[] args) {
        SpringApplication.run(AirSalesApplication.class, args);
    }
}
