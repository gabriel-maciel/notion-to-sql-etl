package com.gm.notionsqletl.persistence.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "workout_set")
public class WorkoutSetEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "notion_id", nullable = false, length = 255)
    private String notionId;

    @Column(name = "training_date", nullable = false)
    private LocalDate trainingDate;

    @Column(name = "day_type", length = 50)
    private String dayType;

    @Column(name = "exercise", length = 100)
    private String exercise;

    @Column(name = "set_number")
    private Integer setNumber;

    @Column(name = "weight")
    private Double weight;

    @Column(name = "reps")
    private Integer reps;

    @Column(name = "rpe")
    private Integer rpe;

    @Column(name = "notes", length = 500)
    private String notes;

    @Column(name = "migrated_at")
    private Instant migratedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNotionId() { return notionId; }
    public void setNotionId(String notionId) { this.notionId = notionId; }

    public LocalDate getTrainingDate() { return trainingDate; }
    public void setTrainingDate(LocalDate trainingDate) { this.trainingDate = trainingDate; }

    public String getDayType() { return dayType; }
    public void setDayType(String dayType) { this.dayType = dayType; }

    public String getExercise() { return exercise; }
    public void setExercise(String exercise) { this.exercise = exercise; }

    public Integer getSetNumber() { return setNumber; }
    public void setSetNumber(Integer setNumber) { this.setNumber = setNumber; }

    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }

    public Integer getReps() { return reps; }
    public void setReps(Integer reps) { this.reps = reps; }

    public Integer getRpe() { return rpe; }
    public void setRpe(Integer rpe) { this.rpe = rpe; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Instant getMigratedAt() { return migratedAt; }
    public void setMigratedAt(Instant migratedAt) { this.migratedAt = migratedAt; }
}
