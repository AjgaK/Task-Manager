package com.example.nbd_projekt.config;

import com.example.nbd_projekt.dto.TaskUpdateRequest;
import com.example.nbd_projekt.model.TaskPriority;
import com.example.nbd_projekt.model.TaskStatus;
import com.example.nbd_projekt.model.TaskType;
import com.example.nbd_projekt.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;
import java.util.List;

@Configuration
@RequiredArgsConstructor
public class DataSeeder {
    private final TaskService taskService;

    @Bean
    CommandLineRunner seed() {
        return args -> {

            if (taskService.getAllTasks().size() > 0) return;

            /* ---------------- HABIT ---------------- */

            createHabit("Morning run", TaskPriority.MEDIUM, TaskStatus.IN_PROGRESS, "Daily");
            createHabit("Drink water", TaskPriority.LOW, TaskStatus.TODO, "Every 2 hours");
            createHabit("No sugar", TaskPriority.HIGH, TaskStatus.COMPLETED, "Daily");

            /* ---------------- STUDY ---------------- */

            createStudy("Math exam", TaskPriority.HIGH, TaskStatus.TODO,
                    "Mathematics", LocalDateTime.now().plusDays(3));

            createStudy("Physics revision", TaskPriority.MEDIUM, TaskStatus.IN_PROGRESS,
                    "Physics", LocalDateTime.now().plusDays(7));

            createStudy("History notes", TaskPriority.LOW, TaskStatus.COMPLETED,
                    "History", LocalDateTime.now().minusDays(1));

            /* ---------------- MEETING ---------------- */

            createMeeting("Team standup", TaskPriority.MEDIUM, TaskStatus.COMPLETED,
                    "Office", "Daily", "Sprint progress");

            createMeeting("Client call", TaskPriority.HIGH, TaskStatus.TODO,
                    "Zoom", "Client", "Project scope");

            createMeeting("Planning session", TaskPriority.MEDIUM, TaskStatus.IN_PROGRESS,
                    "Meeting room", "Internal", "Next sprint");

            /* ---------------- PROJECT ---------------- */

            createProject("Website redesign", TaskPriority.URGENT, TaskStatus.IN_PROGRESS,
                    "Company site", 40);

            createProject("Mobile app", TaskPriority.HIGH, TaskStatus.TODO,
                    "Android app", 120);

            createProject("Portfolio", TaskPriority.LOW, TaskStatus.COMPLETED,
                    "Personal site", 15);

            /* ---------------- CHORE ---------------- */

            createChore("Clean kitchen", TaskPriority.LOW, TaskStatus.COMPLETED,
                    "Cleaning", "Low", 7);

            createChore("Laundry", TaskPriority.MEDIUM, TaskStatus.TODO,
                    "Laundry", "Medium", 3);

            createChore("Vacuum", TaskPriority.HIGH, TaskStatus.IN_PROGRESS,
                    "Housework", "High", 14);

            /* ---------------- OTHER ---------------- */

            createOther("Call bank", TaskPriority.HIGH, TaskStatus.TODO,
                    "Finance");

            createOther("Buy gift", TaskPriority.MEDIUM, TaskStatus.IN_PROGRESS,
                    "Birthday");

            createOther("Car check", TaskPriority.LOW, TaskStatus.COMPLETED,
                    "Maintenance");
        };
    }

    private void createHabit(String title, TaskPriority p, TaskStatus s, String habit) {
        TaskUpdateRequest r = base(title, TaskType.HABIT, p, s);
        r.setHabitType(habit);
        taskService.createTask(r);
    }

    private void createStudy(String title, TaskPriority p, TaskStatus s,
                             String subject,LocalDateTime exam) {
        TaskUpdateRequest r = base(title, TaskType.STUDY, p, s);
        r.setSubject(subject);
        r.setExamDate(exam);
        taskService.createTask(r);
    }

    private void createMeeting(String title, TaskPriority p, TaskStatus s,
                               String loc, String type, String agenda) {
        TaskUpdateRequest r = base(title, TaskType.MEETING, p, s);
        r.setLocation(loc);
        r.setMeetingType(type);
        r.setAgenda(agenda);
        taskService.createTask(r);
    }

    private void createProject(String title, TaskPriority p, TaskStatus s,
                               String name, int hours) {
        TaskUpdateRequest r = base(title, TaskType.PROJECT, p, s);
        r.setProjectName(name);
        r.setEstimatedHours(hours);
        taskService.createTask(r);
    }

    private void createChore(String title, TaskPriority p, TaskStatus s,
                             String type, String effort, int freq) {
        TaskUpdateRequest r = base(title, TaskType.CHORE, p, s);
        r.setChoreType(type);
        r.setEstimatedEffort(effort);
        r.setFrequency(freq);
        taskService.createTask(r);
    }

    private void createOther(String title, TaskPriority p, TaskStatus s,
                             String label) {
        TaskUpdateRequest r = base(title, TaskType.OTHER, p, s);
        r.setCustomLabel(label);
        taskService.createTask(r);
    }
    private TaskUpdateRequest base(String title, TaskType t, TaskPriority p, TaskStatus s) {
        TaskUpdateRequest r = new TaskUpdateRequest();
        r.setTitle(title);
        r.setType(t);
        r.setPriority(p);
        r.setStatus(s);

        if (s == TaskStatus.COMPLETED) {
            r.setDeadline(LocalDateTime.now().minusDays(2));
        } else if (t == TaskType.HABIT) {
            r.setDeadline(null);
        } else if (p == TaskPriority.HIGH) {
            r.setDeadline(LocalDateTime.now().minusDays(1));
        } else if (p == TaskPriority.MEDIUM) {
            r.setDeadline(LocalDateTime.now().plusDays(2));
        } else {
            r.setDeadline(LocalDateTime.now().plusDays(10));
        }

        r.setTags(List.of("seed", t.name().toLowerCase()));
        return r;
    }

}
