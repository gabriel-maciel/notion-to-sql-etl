package com.gm.notionsqletl.integration.notion;

import com.fasterxml.jackson.databind.JsonNode;
import com.gm.notionsqletl.integration.notion.dto.NotionPageDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Component
public class NotionClientImpl implements NotionClient {

    private static final Logger log = LoggerFactory.getLogger(NotionClientImpl.class);

    private static final String PROPERTY_DATE = "Date";
    private static final String PROPERTY_DAY = "Day";
    private static final String PROPERTY_EXERCISE = "Exercise";
    private static final String PROPERTY_SET = "Set";
    private static final String PROPERTY_WEIGHT = "Weight";
    private static final String PROPERTY_REPS = "Reps";
    private static final String PROPERTY_RPE = "RPE";
    private static final String PROPERTY_NOTES = "Notes";

    private static final DateTimeFormatter DATE_ONLY = DateTimeFormatter.ISO_LOCAL_DATE;

    private final WebClient notionWebClient;
    private final NotionRequestFactory requestFactory;

    public NotionClientImpl(WebClient notionWebClient, NotionRequestFactory requestFactory) {
        this.notionWebClient = notionWebClient;
        this.requestFactory = requestFactory;
    }

    @Override
    public List<NotionPageDto> fetchPages() {
        log.info("Fetching pages from Notion API");
        List<NotionPageDto> aggregated = new ArrayList<>();
        String nextCursor = null;
        boolean hasMore;

        try {
            do {
                JsonNode response = queryDatabase(nextCursor);
                if (response == null) {
                    break;
                }

                List<NotionPageDto> chunk = mapResponse(response);
                aggregated.addAll(chunk);

                hasMore = response.path("has_more").asBoolean(false);
                String cursorFromResponse = response.path("next_cursor").isNull()
                        ? null
                        : response.path("next_cursor").asText(null);
                nextCursor = hasMore ? cursorFromResponse : null;
            } while (hasMore && nextCursor != null);
        } catch (WebClientResponseException e) {
            log.error("Notion API responded with status {} and body {}", e.getStatusCode(), e.getResponseBodyAsString(), e);
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to fetch data from Notion", e);
        }

        log.info("Fetched {} pages from Notion", aggregated.size());
        return aggregated;
    }

    private JsonNode queryDatabase(String startCursor) {
        return notionWebClient.post()
                .uri(requestFactory.databasePath())
                .bodyValue(requestFactory.defaultBody(startCursor))
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();
    }

    private List<NotionPageDto> mapResponse(JsonNode response) {
        List<NotionPageDto> mapped = new ArrayList<>();
        JsonNode results = response.path("results");
        if (!results.isArray()) {
            log.warn("Unexpected Notion response: 'results' array missing");
            return mapped;
        }

        for (JsonNode pageNode : results) {
            NotionPageDto dto = mapPage(pageNode);
            if (dto != null) {
                mapped.add(dto);
            }
        }
        return mapped;
    }

    private NotionPageDto mapPage(JsonNode pageNode) {
        JsonNode properties = pageNode.path("properties");
        if (properties.isMissingNode() || properties.isNull()) {
            log.warn("Skipping Notion page {} because properties are missing", pageNode.path("id").asText("unknown"));
            return null;
        }

        NotionPageDto dto = new NotionPageDto();
        dto.setId(pageNode.path("id").asText(null));
        dto.setTrainingDate(readDate(properties, PROPERTY_DATE));
        dto.setDayType(readDay(properties));
        dto.setExercise(readTitle(properties, PROPERTY_EXERCISE));
        dto.setSetNumber(readInteger(properties, PROPERTY_SET));
        dto.setWeight(readDouble(properties, PROPERTY_WEIGHT));
        dto.setReps(readInteger(properties, PROPERTY_REPS));
        dto.setRpe(readInteger(properties, PROPERTY_RPE));
        dto.setNotes(readRichText(properties, PROPERTY_NOTES));

        if (dto.getTrainingDate() == null || dto.getExercise() == null) {
            log.warn("Skipping Notion page {} due to missing required fields (date/exercise)", dto.getId());
            return null;
        }

        return dto;
    }

    private LocalDate readDate(JsonNode properties, String name) {
        JsonNode property = properties.path(name);
        if (property.isMissingNode()) {
            return null;
        }
        JsonNode dateNode = property.path("date");
        if (dateNode.isMissingNode() || dateNode.isNull()) {
            return null;
        }
        String start = dateNode.path("start").asText(null);
        if (start == null) {
            return null;
        }
        String datePortion = start.length() >= 10 ? start.substring(0, 10) : start;
        return LocalDate.parse(datePortion, DATE_ONLY);
    }

    private String readDay(JsonNode properties) {
        String selectValue = readSelect(properties, PROPERTY_DAY);
        if (selectValue != null) {
            return selectValue;
        }
        return readRichText(properties, PROPERTY_DAY);
    }

    private String readSelect(JsonNode properties, String name) {
        JsonNode property = properties.path(name);
        if (property.isMissingNode()) {
            return null;
        }
        JsonNode select = property.path("select");
        if (select.isMissingNode() || select.isNull()) {
            return null;
        }
        return select.path("name").asText(null);
    }

    private String readTitle(JsonNode properties, String name) {
        JsonNode property = properties.path(name);
        if (property.isMissingNode()) {
            return null;
        }
        return extractPlainText(property.path("title"));
    }

    private String readRichText(JsonNode properties, String name) {
        JsonNode property = properties.path(name);
        if (property.isMissingNode()) {
            return null;
        }
        return extractPlainText(property.path("rich_text"));
    }

    private Integer readInteger(JsonNode properties, String name) {
        JsonNode property = properties.path(name);
        if (property.isMissingNode()) {
            return null;
        }
        JsonNode number = property.path("number");
        return number.isNumber() ? number.intValue() : null;
    }

    private Double readDouble(JsonNode properties, String name) {
        JsonNode property = properties.path(name);
        if (property.isMissingNode()) {
            return null;
        }
        JsonNode number = property.path("number");
        return number.isNumber() ? number.doubleValue() : null;
    }

    private String extractPlainText(JsonNode arrayNode) {
        if (!arrayNode.isArray()) {
            return null;
        }
        StringBuilder builder = new StringBuilder();
        arrayNode.forEach(node -> {
            String text = node.path("plain_text").asText(null);
            if (text != null && !text.isBlank()) {
                if (!builder.isEmpty()) {
                    builder.append(' ');
                }
                builder.append(text.strip());
            }
        });
        return builder.isEmpty() ? null : builder.toString();
    }
}
