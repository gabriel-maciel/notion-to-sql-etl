package com.gm.notionsqletl.etl;

import org.springframework.stereotype.Component;

import com.gm.notionsqletl.etl.strategy.MappingStrategy;
import com.gm.notionsqletl.integration.notion.NotionClient;
import com.gm.notionsqletl.integration.notion.dto.NotionPageDto;
import com.gm.notionsqletl.model.WorkoutSet;
import com.gm.notionsqletl.service.WorkoutSetService;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class DefaultEtlPipeline extends EtlPipeline<NotionPageDto, WorkoutSet> {

    private final NotionClient notionClient;
    private final MappingStrategy<NotionPageDto, WorkoutSet> mappingStrategy;
    private final WorkoutSetService workoutSetService;

    public DefaultEtlPipeline(NotionClient notionClient,
                              MappingStrategy<NotionPageDto, WorkoutSet> mappingStrategy,
                              WorkoutSetService workoutSetService) {
        this.notionClient = notionClient;
        this.mappingStrategy = mappingStrategy;
        this.workoutSetService = workoutSetService;
    }

    @Override
    protected List<NotionPageDto> extract() {
        return notionClient.fetchPages();
    }

    @Override
    protected List<WorkoutSet> transform(List<NotionPageDto> input) {
        return input.stream()
                .map(mappingStrategy::map)
                .collect(Collectors.toList());
    }

    @Override
    protected int load(List<WorkoutSet> input) {
        return workoutSetService.save(input);
    }
}
