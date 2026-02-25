package com.gdgp.metric;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.gdgp.metric.mapper")
public class MetricApplication {
    public static void main(String[] args) {
        SpringApplication.run(MetricApplication.class, args);
    }
}
