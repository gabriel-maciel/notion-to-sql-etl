package com.gm.notionsqletl.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class NotionConfig {

    @Value("${notion.database.id}")
    private String databaseId;

    public String getDatabaseId() {
        return databaseId;
    }
}
