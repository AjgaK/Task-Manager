package com.example.nbd_projekt.controller;

import com.example.nbd_projekt.dto.TaskUpdateRequest;
import com.example.nbd_projekt.model.Task;
import com.example.nbd_projekt.model.TaskPriority;
import com.example.nbd_projekt.model.TaskStatus;
import com.example.nbd_projekt.model.TaskType;
import com.example.nbd_projekt.service.TaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
@Slf4j
public class TaskController {
    private final TaskService taskService;

    @GetMapping("/tasks/new")
    public String newTaskForm(Model model) {
        model.addAttribute("task", new TaskUpdateRequest());
        return "create";
    }

    @PostMapping("/tasks/create")
    public String createTask(@ModelAttribute TaskUpdateRequest req) {
        Task created = taskService.createTask(req);
        return "redirect:/tasks/details/" + created.getId();
    }

    @GetMapping("/")
    public String getAllTasks(Model model) {
        List<Task> tasks = taskService.getAllTasks();
        model.addAttribute("tasks", tasks);
        return "all";
    }

    @GetMapping("/tasks/details/{id}")
    public String getTaskById(@PathVariable String id, Model model) {
        Task task = taskService.getTaskById(id);
        model.addAttribute("task", task);
        return "task";
    }

    // GET mapping to display the edit form
    @GetMapping("/tasks/edit/{id}")
    public String editTaskForm(@PathVariable String id, Model model) {
        Task task = taskService.getTaskById(id);
        model.addAttribute("task", task);
        return "update";
    }

    @PostMapping("/tasks/update/{id}")
    public String update(@PathVariable String id, @ModelAttribute TaskUpdateRequest req) {
        taskService.updateTask(id, req);
        return "redirect:/tasks/details/" + id;
    }

    // DELETE
    @PostMapping("/tasks/delete/{id}")
    public String deleteTask(@PathVariable String id) {
        taskService.deleteTask(id);
        return "redirect:/";
    }

    @GetMapping("/tasks/filtered")
    public String filteredTasks(
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) TaskPriority priority,
            @RequestParam(required = false) TaskType type,
            Model model
    ) {
        List<Task> tasks = taskService.getFilteredTasks(status, priority, type);

        model.addAttribute("tasks", tasks);

        model.addAttribute("status", status);
        model.addAttribute("priority", priority);
        model.addAttribute("type", type);

        return "filtered";
    }

    @GetMapping("/stats")
    public String stats(Model model) {
        double avg = taskService.getAveragePriority();
        long overDue = taskService.countOverdue();
        double completionRate = taskService.getCompletionRate();
        model.addAttribute("avgPriority", avg);
        model.addAttribute("overdueCount", overDue);
        model.addAttribute("completionRate", completionRate);
        return "stats";
    }


}

