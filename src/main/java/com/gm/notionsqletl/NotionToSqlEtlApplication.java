package com.gm.notionsqletl;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class NotionToSqlEtlApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotionToSqlEtlApplication.class, args);
    }
}
