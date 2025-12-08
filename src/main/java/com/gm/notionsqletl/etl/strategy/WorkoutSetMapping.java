package com.gm.notionsqletl.etl.strategy;

import org.springframework.stereotype.Component;

import com.gm.notionsqletl.integration.notion.dto.NotionPageDto;
import com.gm.notionsqletl.model.WorkoutSet;

@Component
public class WorkoutSetMapping implements MappingStrategy<NotionPageDto, WorkoutSet> {

    @Override
    public WorkoutSet map(NotionPageDto input) {
        WorkoutSet set = new WorkoutSet();
        set.setNotionId(input.getId());
        set.setTrainingDate(input.getTrainingDate());
        set.setDayType(input.getDayType());
        set.setExercise(input.getExercise());
        set.setSetNumber(input.getSetNumber());
        set.setWeight(input.getWeight());
        set.setReps(input.getReps());
        set.setRpe(input.getRpe());
        set.setNotes(input.getNotes());
        return set;
    }
}
