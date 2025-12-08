package com.gm.notionsqletl.service;

import org.springframework.stereotype.Service;

import com.gm.notionsqletl.model.WorkoutSet;
import com.gm.notionsqletl.persistence.entity.WorkoutSetEntity;
import com.gm.notionsqletl.persistence.repository.WorkoutSetRepository;

import java.time.Instant;
import java.util.List;

@Service
public class WorkoutSetService {

    private final WorkoutSetRepository repository;

    public WorkoutSetService(WorkoutSetRepository repository) {
        this.repository = repository;
    }

    public int save(List<WorkoutSet> sets) {
        int processed = 0;
        for (WorkoutSet set : sets) {
            WorkoutSetEntity entity = repository
                    .findByNotionIdAndSetNumber(set.getNotionId(), set.getSetNumber())
                    .orElseGet(WorkoutSetEntity::new);

            entity.setNotionId(set.getNotionId());
            entity.setTrainingDate(set.getTrainingDate());
            entity.setDayType(set.getDayType());
            entity.setExercise(set.getExercise());
            entity.setSetNumber(set.getSetNumber());
            entity.setWeight(set.getWeight());
            entity.setReps(set.getReps());
            entity.setRpe(set.getRpe());
            entity.setNotes(set.getNotes());
            entity.setMigratedAt(Instant.now());

            repository.save(entity);
            processed++;
        }
        return processed;
    }
}
