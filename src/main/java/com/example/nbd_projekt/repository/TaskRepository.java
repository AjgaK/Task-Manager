package com.example.nbd_projekt.repository;

import com.example.nbd_projekt.model.Task;
import com.example.nbd_projekt.model.TaskPriority;
import com.example.nbd_projekt.model.TaskStatus;
import com.example.nbd_projekt.model.TaskType;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TaskRepository extends MongoRepository<Task, String> {
    List<Task> findByStatus(TaskStatus status);
    List<Task> findByPriority(TaskPriority priority);
    List<Task> findByType(TaskType type);
    List<Task> findByStatusAndPriorityAndType(TaskStatus status, TaskPriority priority, TaskType type);
    List<Task> findByStatusAndPriority(TaskStatus status, TaskPriority priority);
    List<Task> findByStatusAndType(TaskStatus status, TaskType type);
    List<Task> findByPriorityAndType(TaskPriority priority, TaskType type);
}