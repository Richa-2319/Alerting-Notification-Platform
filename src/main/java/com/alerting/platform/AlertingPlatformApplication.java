package com.alerting.platform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AlertingPlatformApplication {
    public static void main(String[] args) {
        SpringApplication.run(AlertingPlatformApplication.class, args);
    }
}