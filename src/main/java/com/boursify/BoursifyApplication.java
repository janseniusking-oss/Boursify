package com.boursify;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BoursifyApplication {

    public static void main(String[] args) {
        SpringApplication.run(BoursifyApplication.class, args);
    }
}
