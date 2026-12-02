package com.smartbite;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableTransactionManagement
@EnableScheduling
public class SmartBiteApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartBiteApplication.class, args);
    }
}
