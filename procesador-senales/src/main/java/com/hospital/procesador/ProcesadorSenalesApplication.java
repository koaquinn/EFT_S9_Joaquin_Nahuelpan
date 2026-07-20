package com.hospital.procesador;

import com.hospital.procesador.config.AppProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AppProperties.class)
public class ProcesadorSenalesApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProcesadorSenalesApplication.class, args);
    }
}
