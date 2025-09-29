package com.astro.schedule;

import java.time.LocalTime;

public class Task implements Comparable<Task> {
    private final String description;
    private final LocalTime startTime;
    private final LocalTime endTime;
    private final Priority priority;
    private boolean completed;

    public Task(String description, LocalTime startTime, LocalTime endTime, Priority priority) {
        this.description = description;
        this.startTime = startTime;
        this.endTime = endTime;
        this.priority = priority;
        this.completed = false;
    }

    public String getDescription() { return description; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public Priority getPriority() { return priority; }
    public boolean isCompleted() { return completed; }
    public void markCompleted() { this.completed = true; }

    public String toDisplayString() {
        String comp = completed ? " [Completed]" : "";
        return String.format("%s - %s: %s [%s]%s", startTime, endTime, description, priority, comp);
    }

    @Override
    public int compareTo(Task o) {
        return this.startTime.compareTo(o.startTime);
    }
}
