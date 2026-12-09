package com.dupolvo.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.util.TimeZone;

@SpringBootApplication
@EnableScheduling
public class DupolvoApplication {
    public static void main(String[] args) {
        // O Render roda em UTC; horarios de aposta e de sorteio (20h) sao de Brasilia.
        TimeZone.setDefault(TimeZone.getTimeZone("America/Sao_Paulo"));
        SpringApplication.run(DupolvoApplication.class, args);
    }
}
