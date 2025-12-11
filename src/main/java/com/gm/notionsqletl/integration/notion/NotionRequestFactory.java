package com.gm.notionsqletl.integration.notion;

import org.springframework.stereotype.Component;

import com.gm.notionsqletl.config.NotionConfig;

import java.util.HashMap;
import java.util.Map;

@Component
public class NotionRequestFactory {

    private final NotionConfig notionConfig;

    public NotionRequestFactory(NotionConfig notionConfig) {
        this.notionConfig = notionConfig;
    }

    public String databasePath() {
        return "/databases/" + notionConfig.getDatabaseId() + "/query";
    }

    public Map<String, Object> defaultBody() {
        return defaultBody(null);
    }

    public Map<String, Object> defaultBody(String startCursor) {
        Map<String, Object> body = new HashMap<>();
        body.put("page_size", 100);
        if (startCursor != null) {
            body.put("start_cursor", startCursor);
        }
        return body;
    }
}
