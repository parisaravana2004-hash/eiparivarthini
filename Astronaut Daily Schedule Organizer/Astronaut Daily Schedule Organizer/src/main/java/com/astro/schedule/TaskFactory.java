package com.astro.schedule;

import java.time.LocalTime;

public class TaskFactory {
    public static Task createTask(String description, LocalTime start, LocalTime end, Priority priority) throws InvalidTimeException {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Description cannot be empty");
        }
        if (start == null || end == null) {
            throw new InvalidTimeException("Start time and end time must be provided");
        }
        if (end.isBefore(start) || end.equals(start)) {
            throw new InvalidTimeException("End time must be after start time");
        }
        return new Task(description.trim(), start, end, priority);
    }
}
