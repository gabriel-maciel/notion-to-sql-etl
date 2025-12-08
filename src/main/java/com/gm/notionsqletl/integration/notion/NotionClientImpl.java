package com.gm.notionsqletl.integration.notion;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.gm.notionsqletl.integration.notion.dto.NotionPageDto;

import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class NotionClientImpl implements NotionClient {

    private static final Logger log = LoggerFactory.getLogger(NotionClientImpl.class);

    private final WebClient notionWebClient;
    private final NotionRequestFactory requestFactory;

    public NotionClientImpl(WebClient notionWebClient, NotionRequestFactory requestFactory) {
        this.notionWebClient = notionWebClient;
        this.requestFactory = requestFactory;
    }

    @Override
    public List<NotionPageDto> fetchPages() {
        // TODO: Implement actual call to Notion API and mapping of response.
        // For now we return a small stub list so the pipeline can be tested.
        log.info("Fetching pages from Notion (stub implementation).");

        List<NotionPageDto> list = new ArrayList<>();
        NotionPageDto dto = new NotionPageDto();
        dto.setId("stub-notion-id-1");
        dto.setTrainingDate(LocalDate.now());
        dto.setDayType("lunes_fb");
        dto.setExercise("hack squat");
        dto.setSetNumber(1);
        dto.setWeight(60.0);
        dto.setReps(8);
        dto.setRpe(8);
        dto.setNotes("stub data");
        list.add(dto);

        return list;
    }

    // Example skeleton for future real implementation
    @SuppressWarnings("unused")
    private Mono<String> queryDatabaseRaw() {
        return notionWebClient.post()
                .uri(requestFactory.databasePath())
                .bodyValue(requestFactory.defaultBody())
                .retrieve()
                .bodyToMono(String.class);
    }
}
