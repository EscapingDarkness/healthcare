package com.example.healthcare;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@MapperScan("com.example.healthcare.repository.mapper")
@SpringBootApplication
public class HealthcareBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(HealthcareBackendApplication.class, args);
    }
}
