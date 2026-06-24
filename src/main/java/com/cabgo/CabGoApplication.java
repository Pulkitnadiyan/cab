package com.cabgo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class CabGoApplication {

    public static void main(String[] args) {
        SpringApplication.run(CabGoApplication.class, args);
    }
}
