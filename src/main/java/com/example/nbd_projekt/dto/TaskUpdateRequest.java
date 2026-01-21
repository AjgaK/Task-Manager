package com.example.nbd_projekt.dto;

import com.example.nbd_projekt.model.TaskPriority;
import com.example.nbd_projekt.model.TaskStatus;
import com.example.nbd_projekt.model.TaskType;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class TaskUpdateRequest {
    // base fields
    private String id;
    private String title;
    private TaskType type;
    private TaskPriority priority;
    private TaskStatus status;
    private LocalDateTime lastUpdated;
    private List<String> tags;
    private LocalDateTime deadline;

    // HABIT
    private String habitType;

    // STUDY
    private String subject;
    private LocalDateTime examDate;

    // MEETING
    private String location;
    private String meetingType;
    private String agenda;

    // PROJECT
    private String projectName;
    private Integer estimatedHours;

    // CHORE
    private String choreType;
    private String estimatedEffort;
    private Integer frequency;

    // OTHER
    private String customLabel;
}

