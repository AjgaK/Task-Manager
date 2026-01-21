package com.example.nbd_projekt.service;

import com.example.nbd_projekt.dto.TaskUpdateRequest;
import com.example.nbd_projekt.model.*;

import java.time.LocalDateTime;
import java.util.List;

public interface TaskServiceInterface {
    Task createTask(TaskUpdateRequest req);
    Task updateTask(String id, TaskUpdateRequest req);
    void deleteTask(String id);
    Task getTaskById(String id);
    List<Task> getAllTasks();
    List<Task> getFilteredTasks(TaskStatus status, TaskPriority priority, TaskType type);
    double getAveragePriority();
    long countOverdue();
    double getCompletionRate();
}
