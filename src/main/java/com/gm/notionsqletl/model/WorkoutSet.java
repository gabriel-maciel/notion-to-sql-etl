package com.gm.notionsqletl.model;

import java.time.LocalDate;

public class WorkoutSet {

    private String notionId;
    private LocalDate trainingDate;
    private String dayType;
    private String exercise;
    private Integer setNumber;
    private Double weight;
    private Integer reps;
    private Integer rpe;
    private String notes;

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
}
