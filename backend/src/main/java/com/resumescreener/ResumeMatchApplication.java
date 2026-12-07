package com.resumescreener;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ResumeMatchApplication {

    public static void main(String[] args) {
        SpringApplication.run(ResumeMatchApplication.class, args);
    }
}
