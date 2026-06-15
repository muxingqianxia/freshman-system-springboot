package com.freshman;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.freshman.mapper")
public class FreshmanApplication {

    public static void main(String[] args) {
        SpringApplication.run(FreshmanApplication.class, args);
    }
}
