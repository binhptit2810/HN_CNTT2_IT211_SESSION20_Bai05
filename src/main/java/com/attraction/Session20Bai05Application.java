package com.attraction;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class Session20Bai05Application {

    public static void main(String[] args) {
        SpringApplication.run(Session20Bai05Application.class, args);
    }
}
