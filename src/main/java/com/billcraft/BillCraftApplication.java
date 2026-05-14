package com.billcraft;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BillCraftApplication {
    public static void main(String[] args) {
        SpringApplication.run(BillCraftApplication.class, args);
    }
}
