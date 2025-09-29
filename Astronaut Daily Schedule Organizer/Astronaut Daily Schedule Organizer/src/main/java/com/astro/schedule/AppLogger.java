package com.astro.schedule;

import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class AppLogger {
    private static final Logger LOGGER = Logger.getLogger("AstronautSchedule");
    private static volatile boolean initialized = false;

    public static void init() {
        if (initialized) return;
        synchronized (AppLogger.class) {
            if (initialized) return;
            try {
                LOGGER.setLevel(Level.ALL);
                FileHandler fh = new FileHandler("astronaut_schedule.log", true);
                fh.setFormatter(new SimpleFormatter());
                LOGGER.addHandler(fh);
            } catch (IOException e) {
                System.err.println("Failed to setup file logger: " + e.getMessage());
            }
            initialized = true;
        }
    }

    public static Logger getLogger() { return LOGGER; }
}
