package com.gm.notionsqletl.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gm.notionsqletl.persistence.entity.WorkoutSetEntity;

import java.util.Optional;

public interface WorkoutSetRepository extends JpaRepository<WorkoutSetEntity, Long> {

    Optional<WorkoutSetEntity> findByNotionIdAndSetNumber(String notionId, Integer setNumber);
}
