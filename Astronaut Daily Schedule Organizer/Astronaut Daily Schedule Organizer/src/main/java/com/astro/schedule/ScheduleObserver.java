package com.astro.schedule;

public interface ScheduleObserver {
    void onConflictDetected(Task existing, Task attempted);
}
