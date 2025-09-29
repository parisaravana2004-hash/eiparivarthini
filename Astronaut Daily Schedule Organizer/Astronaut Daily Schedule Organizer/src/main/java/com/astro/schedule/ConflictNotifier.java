package com.astro.schedule;

public class ConflictNotifier implements ScheduleObserver {
    @Override
    public void onConflictDetected(Task existing, Task attempted) {
        System.out.printf("Error: Task '%s' (%s - %s) conflicts with attempted task '%s' (%s - %s)%n",
                existing.getDescription(), existing.getStartTime(), existing.getEndTime(),
                attempted.getDescription(), attempted.getStartTime(), attempted.getEndTime());
    }
}
