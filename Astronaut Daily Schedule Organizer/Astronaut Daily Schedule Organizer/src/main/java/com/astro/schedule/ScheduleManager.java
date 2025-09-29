package com.astro.schedule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;

public class ScheduleManager {
    private static volatile ScheduleManager instance;
    private final List<Task> tasks;
    private final List<ScheduleObserver> observers;

    private ScheduleManager() {
        this.tasks = new CopyOnWriteArrayList<>();
        this.observers = new ArrayList<>();
    }

    public static ScheduleManager getInstance() {
        if (instance == null) {
            synchronized (ScheduleManager.class) {
                if (instance == null) {
                    instance = new ScheduleManager();
                }
            }
        }
        return instance;
    }

    public void registerObserver(ScheduleObserver obs) {
        observers.add(obs);
    }

    public void unregisterObserver(ScheduleObserver obs) {
        observers.remove(obs);
    }

    public synchronized void addTask(Task t) throws TaskConflictException {
        Optional<Task> conflict = tasks.stream().filter(existing -> overlaps(existing, t)).findFirst();
        if (conflict.isPresent()) {
            AppLogger.getLogger().warning("Task conflict detected: " + conflict.get().getDescription());
            for (ScheduleObserver o : observers) {
                try { o.onConflictDetected(conflict.get(), t); } catch (Exception ex) { AppLogger.getLogger().log(Level.WARNING, "Observer failed", ex); }
            }
            throw new TaskConflictException("Task conflicts with existing task: " + conflict.get().getDescription());
        }
        tasks.add(t);
        AppLogger.getLogger().info("Task added: " + t.getDescription());
    }

    public synchronized void removeTask(String description) throws TaskNotFoundException {
        Optional<Task> match = tasks.stream().filter(x -> x.getDescription().equalsIgnoreCase(description)).findFirst();
        if (match.isEmpty()) throw new TaskNotFoundException("Task not found: " + description);
        tasks.remove(match.get());
        AppLogger.getLogger().info("Task removed: " + description);
    }

    public synchronized void updateTask(String oldDescription, Task updated) throws TaskNotFoundException, TaskConflictException {
        Task existing = findTaskByDescription(oldDescription);
        tasks.remove(existing);
        try {
            Optional<Task> conflict = tasks.stream().filter(t -> overlaps(t, updated)).findFirst();
            if (conflict.isPresent()) {
                tasks.add(existing);
                for (ScheduleObserver o : observers) {
                    try { o.onConflictDetected(conflict.get(), updated); } catch (Exception ex) { AppLogger.getLogger().log(Level.WARNING, "Observer failed", ex); }
                }
                throw new TaskConflictException("Updated task conflicts with: " + conflict.get().getDescription());
            }
            tasks.add(updated);
            AppLogger.getLogger().info("Task updated: " + oldDescription + " -> " + updated.getDescription());
        } catch (RuntimeException ex) {
            tasks.add(existing);
            throw ex;
        }
    }

    public synchronized void markTaskCompleted(String description) throws TaskNotFoundException {
        Task t = findTaskByDescription(description);
        t.markCompleted();
        AppLogger.getLogger().info("Task marked completed: " + description);
    }

    public Task findTaskByDescription(String description) throws TaskNotFoundException {
        return tasks.stream().filter(x -> x.getDescription().equalsIgnoreCase(description)).findFirst()
                .orElseThrow(() -> new TaskNotFoundException("Task not found: " + description));
    }

    public List<Task> getTasksSorted() {
        List<Task> copy = new ArrayList<>(tasks);
        Collections.sort(copy);
        return copy;
    }

    private boolean overlaps(Task a, Task b) {
        return a.getStartTime().isBefore(b.getEndTime()) && b.getStartTime().isBefore(a.getEndTime());
    }
}
