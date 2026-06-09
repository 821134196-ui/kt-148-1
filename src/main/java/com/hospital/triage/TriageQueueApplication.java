package com.hospital.triage;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.hospital.triage.mapper")
@EnableScheduling
public class TriageQueueApplication {

    public static void main(String[] args) {
        SpringApplication.run(TriageQueueApplication.class, args);
    }
}
