package com.example.nbd_projekt.model;

import java.util.Map;

public class TaskStatistics {
    private long totalTasks;
    private Map<String, Long> tasksByStatus;
    private Map<String, Long> tasksByPriority;
    private Map<String, Long> tasksByType;
    private double averagePriority;
}
