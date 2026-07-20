package com.hospital.senales;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ProductorSenalesApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProductorSenalesApplication.class, args);
    }
}
