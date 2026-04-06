package com.zhfk;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.mybatis.spring.annotation.MapperScan;

@SpringBootApplication
@MapperScan("com.zhfk.mapper")
public class ExpenseControlApplication {
    public static void main(String[] args) {
        SpringApplication.run(ExpenseControlApplication.class, args);
    }
}