package com.astro.schedule;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;
import java.util.logging.Level;

public class Main {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    public static void main(String[] args) {
        AppLogger.init();
        AppLogger.getLogger().info("Astronaut Schedule Organizer starting...");

        ScheduleManager manager = ScheduleManager.getInstance();
        manager.registerObserver(new ConflictNotifier());

        Scanner sc = new Scanner(System.in);
        boolean running = true;

        while (running) {
            try {
                showMenu();
                String choice = sc.nextLine().trim();
                switch (choice) {
                    case "1" -> addTaskFlow(sc, manager);
                    case "2" -> removeTaskFlow(sc, manager);
                    case "3" -> viewTasksFlow(manager);
                    case "4" -> editTaskFlow(sc, manager);
                    case "5" -> markCompletedFlow(sc, manager);
                    case "6" -> {
                        AppLogger.getLogger().info("Exiting application...");
                        running = false;
                    }
                    default -> System.out.println("Please choose a valid option (1-6).");
                }
            } catch (Exception ex) {
                AppLogger.getLogger().log(Level.SEVERE, "Unexpected error in main loop", ex);
                System.out.println("An unexpected error occurred: " + ex.getMessage());
            }
        }
        sc.close();
    }

    private static void showMenu() {
        System.out.println("\n=== Astronaut Daily Schedule Organizer ===");
        System.out.println("1. Add Task");
        System.out.println("2. Remove Task");
        System.out.println("3. View Tasks");
        System.out.println("4. Edit Task");
        System.out.println("5. Mark Task Completed");
        System.out.println("6. Exit");
        System.out.print("Choose an option: ");
    }

    private static void addTaskFlow(Scanner sc, ScheduleManager manager) {
        try {
            System.out.print("Description: ");
            String desc = sc.nextLine().trim();
            System.out.print("Start Time (HH:mm): ");
            String sStart = sc.nextLine().trim();
            System.out.print("End Time (HH:mm): ");
            String sEnd = sc.nextLine().trim();
            System.out.print("Priority (LOW, MEDIUM, HIGH): ");
            String sPriority = sc.nextLine().trim().toUpperCase();

            LocalTime start = LocalTime.parse(sStart, TIME_FMT);
            LocalTime end = LocalTime.parse(sEnd, TIME_FMT);
            Priority priority = Priority.valueOf(sPriority);

            Task t = TaskFactory.createTask(desc, start, end, priority);
            manager.addTask(t);
            System.out.println("Task added successfully.");
        } catch (InvalidTimeException | TaskConflictException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            AppLogger.getLogger().log(Level.WARNING, "Failed to add task", e);
            System.out.println("Failed to add task: " + e.getMessage());
        }
    }

    private static void removeTaskFlow(Scanner sc, ScheduleManager manager) {
        System.out.print("Enter task description to remove: ");
        String desc = sc.nextLine().trim();
        try {
            manager.removeTask(desc);
            System.out.println("Task removed successfully.");
        } catch (TaskNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void viewTasksFlow(ScheduleManager manager) {
        List<Task> tasks = manager.getTasksSorted();
        if (tasks.isEmpty()) {
            System.out.println("No tasks scheduled for the day.");
            return;
        }
        System.out.println("\n--- Scheduled Tasks ---");
        for (Task t : tasks) {
            System.out.println(t.toDisplayString());
        }
    }

    private static void editTaskFlow(Scanner sc, ScheduleManager manager) {
        System.out.print("Enter task description to edit: ");
        String desc = sc.nextLine().trim();
        try {
            Task existing = manager.findTaskByDescription(desc);
            System.out.println("Editing Task: " + existing.toDisplayString());

            System.out.print("New Description (leave blank to keep): ");
            String newDesc = sc.nextLine();
            System.out.print("New Start Time (HH:mm) (leave blank to keep): ");
            String sStart = sc.nextLine().trim();
            System.out.print("New End Time (HH:mm) (leave blank to keep): ");
            String sEnd = sc.nextLine().trim();
            System.out.print("New Priority (LOW, MEDIUM, HIGH) (leave blank to keep): ");
            String sPriority = sc.nextLine().trim();

            LocalTime start = sStart.isEmpty() ? existing.getStartTime() : LocalTime.parse(sStart, TIME_FMT);
            LocalTime end = sEnd.isEmpty() ? existing.getEndTime() : LocalTime.parse(sEnd, TIME_FMT);
            Priority priority = sPriority.isEmpty() ? existing.getPriority() : Priority.valueOf(sPriority.toUpperCase());
            String finalDesc = newDesc.isEmpty() ? existing.getDescription() : newDesc.trim();

            Task updated = TaskFactory.createTask(finalDesc, start, end, priority);
            manager.updateTask(existing.getDescription(), updated);
            System.out.println("Task updated successfully.");
        } catch (TaskNotFoundException | InvalidTimeException | TaskConflictException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            AppLogger.getLogger().log(Level.WARNING, "Failed to edit task", e);
            System.out.println("Failed to edit task: " + e.getMessage());
        }
    }

    private static void markCompletedFlow(Scanner sc, ScheduleManager manager) {
        System.out.print("Enter task description to mark completed: ");
        String desc = sc.nextLine().trim();
        try {
            manager.markTaskCompleted(desc);
            System.out.println("Task marked as completed.");
        } catch (TaskNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
