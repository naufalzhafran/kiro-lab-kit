package com.labbank.va;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class VaApplication {

    public static void main(String[] args) {
        SpringApplication.run(VaApplication.class, args);
    }
}
