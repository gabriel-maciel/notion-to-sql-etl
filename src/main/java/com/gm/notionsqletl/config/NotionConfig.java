package com.gm.notionsqletl.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "notion")
public class NotionConfig {

    private final Api api = new Api();
    private final Database database = new Database();

    public Api getApi() {
        return api;
    }

    public Database getDatabase() {
        return database;
    }

    public String getDatabaseId() {
        return database.getId();
    }

    public static class Api {
        private String url;
        private String version;
        private String key;

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getVersion() {
            return version;
        }

        public void setVersion(String version) {
            this.version = version;
        }

        public String getKey() {
            return key;
        }

        public void setKey(String key) {
            this.key = key;
        }
    }

    public static class Database {
        private String id;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }
    }
}
