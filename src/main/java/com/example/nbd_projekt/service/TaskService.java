package com.example.nbd_projekt.service;

import com.example.nbd_projekt.dto.TaskUpdateRequest;
import com.example.nbd_projekt.exception.TaskNotFoundException;
import com.example.nbd_projekt.model.*;
import com.example.nbd_projekt.repository.TaskRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.aggregation.ComparisonOperators;
import org.springframework.data.mongodb.core.aggregation.ConditionalOperators;
import org.bson.Document;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

import static com.mongodb.client.model.Aggregates.group;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.*;

@Service
@Slf4j
@AllArgsConstructor
public class TaskService implements TaskServiceInterface {
    private final TaskRepository taskRepository;
    private final MongoTemplate mongoTemplate;
    @Override
    public Task createTask(TaskUpdateRequest req) {

        Task task = switch (req.getType()) {
            case HABIT -> new HabitTask();
            case STUDY -> new StudyTask();
            case MEETING -> new MeetingTask();
            case PROJECT -> new ProjectTask();
            case CHORE -> new ChoreTask();
            case OTHER -> new OtherTask();
        };
        task = createBase(task, req);
        task = taskRepository.save(task);
        log.info("Task created successfully with ID: {}", task.getId());
        return task;
    }

    @Override
    public Task updateTask(String id, TaskUpdateRequest req) {
        log.info("Updating task with ID: {}", id);

        Task existing = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Task not found with id: " + id));

        Task updated = buildTaskFromRequest(existing, req);
        updated = taskRepository.save(updated);
        log.info("Task updated successfully: {}", id);
        return updated;
    }
    private Task buildTaskFromRequest(Task existing, TaskUpdateRequest req) {
        boolean typeChanged = existing.getType() != req.getType();

        Task base = typeChanged ? switch (req.getType()) {
            case HABIT -> new HabitTask();
            case STUDY -> new StudyTask();
            case MEETING -> new MeetingTask();
            case PROJECT -> new ProjectTask();
            case CHORE -> new ChoreTask();
            case OTHER -> new OtherTask();
        } : existing;

        base = createBase(base, req);
        base.setId(existing.getId());

        return base;
    }
    @Override
    public void deleteTask(String id) {
        log.info("Deleting task with ID: " + id);
        if (!taskRepository.existsById(id)) {
            throw new TaskNotFoundException("Task not found with id: " + id);
        }
        taskRepository.deleteById(id);
        log.info("Task deleted successfully: " + id);
    }

    @Override
    public Task getTaskById(String id) {
        log.info("Fetching task with ID: " + id);

        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Task not found with id: " + id));

        return task;
    }

    @Override
    public List<Task> getAllTasks() {
        log.info("Fetching all tasks");
        return taskRepository.findAll();
    }

    @Override
    public List<Task> getFilteredTasks(TaskStatus status, TaskPriority priority, TaskType type) {
        boolean hasStatus = status != null;
        boolean hasPriority = priority != null;
        boolean hasType = type != null;

        if (hasStatus && hasPriority && hasType) {
            return taskRepository.findByStatusAndPriorityAndType(status, priority, type);
        }
        if (hasStatus && hasPriority) {
            return taskRepository.findByStatusAndPriority(status, priority);
        }
        if (hasStatus && hasType) {
            return taskRepository.findByStatusAndType(status, type);
        }
        if (hasPriority && hasType) {
            return taskRepository.findByPriorityAndType(priority, type);
        }
        if (hasStatus) {
            return taskRepository.findByStatus(status);
        }
        if (hasPriority) {
            return taskRepository.findByPriority(priority);
        }
        if (hasType) {
            return taskRepository.findByType(type);
        }
        return taskRepository.findAll();
    }
    @Override
    public double getAveragePriority() {

        Aggregation agg = newAggregation(
                Aggregation.project()
                        .and(
                                ConditionalOperators.switchCases(
                                        ConditionalOperators.Switch.CaseOperator
                                                .when(ComparisonOperators.Eq.valueOf("priority").equalToValue("LOW"))
                                                .then(1),
                                        ConditionalOperators.Switch.CaseOperator
                                                .when(ComparisonOperators.Eq.valueOf("priority").equalToValue("MEDIUM"))
                                                .then(2),
                                        ConditionalOperators.Switch.CaseOperator
                                                .when(ComparisonOperators.Eq.valueOf("priority").equalToValue("HIGH"))
                                                .then(3)
                                ).defaultTo(0)
                        ).as("p"),
                Aggregation.group().avg("p").as("avg")
        );


        AggregationResults<Document> res = mongoTemplate.aggregate(agg, "tasks", Document.class);
        Document doc = res.getUniqueMappedResult();
        if (doc == null || doc.get("avg") == null) {
            return 0.0;
        }

        return doc.getDouble("avg");
    }
    @Override
    public long countOverdue() {
        Aggregation agg = newAggregation(
                match(Criteria
                        .where("deadline").ne(null).lt(LocalDateTime.now())
                        .and("status").ne("COMPLETED")),
                count().as("count")
        );

        AggregationResults<Document> res = mongoTemplate.aggregate(agg, "tasks", Document.class);
        Document doc = res.getUniqueMappedResult();
        if (doc == null || doc.get("count") == null) return 0L;
        return ((Number) doc.get("count")).longValue();
    }
    @Override
    public double getCompletionRate() {
        long total = taskRepository.count();
        if (total == 0) return 0;

        Aggregation agg = newAggregation(
                match(Criteria.where("status").is("COMPLETED")),
                count().as("count")
        );

        AggregationResults<Document> res = mongoTemplate.aggregate(agg, "tasks", Document.class);
        Document doc = res.getUniqueMappedResult();
        long completed = (doc == null || doc.get("count") == null) ? 0L : ((Number) doc.get("count")).longValue();

        return (double) completed / (double) total;
    }
    private Task createBase (Task task, TaskUpdateRequest req) {
        // base fields
        task.setTitle(req.getTitle());
        task.setType(req.getType());
        task.setPriority(req.getPriority());
        task.setStatus(req.getStatus());
        task.setDeadline(req.getDeadline());
        task.setTags(req.getTags());
        task.setLastUpdated(LocalDateTime.now());

        // subtype fields
        switch (req.getType()) {
            case HABIT -> ((HabitTask) task)
                    .setHabitType(blankToNull(req.getHabitType()));

            case STUDY -> {
                StudyTask st = (StudyTask) task;
                st.setSubject(blankToNull(req.getSubject()));
                st.setExamDate(req.getExamDate());
            }

            case MEETING -> {
                MeetingTask mt = (MeetingTask) task;
                mt.setLocation(blankToNull(req.getLocation()));
                mt.setMeetingType(blankToNull(req.getMeetingType()));
                mt.setAgenda(blankToNull(req.getAgenda()));
            }

            case PROJECT -> {
                ProjectTask pt = (ProjectTask) task;
                pt.setProjectName(blankToNull(req.getProjectName()));
                pt.setEstimatedHours(req.getEstimatedHours());
            }

            case CHORE -> {
                ChoreTask ct = (ChoreTask) task;
                ct.setChoreType(blankToNull(req.getChoreType()));
                ct.setEstimatedEffort(blankToNull(req.getEstimatedEffort()));
                ct.setFrequency(req.getFrequency());
            }

            case OTHER -> ((OtherTask) task)
                    .setCustomLabel(blankToNull(req.getCustomLabel()));
        }
        return task;
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
