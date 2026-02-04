package com.task.task_tracker;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TaskTrackerApplication {

    private static final Logger logger = LoggerFactory.getLogger(TaskTrackerApplication.class);

    public static void main(String[] args) {
        logger.info("Starting Task Tracker Application...");
        logger.info("Java Version: {}", System.getProperty("java.version"));
        logger.info("Spring Boot Version: 3.2.1");
        
        try {
            SpringApplication.run(TaskTrackerApplication.class, args);
            logger.info("Task Tracker Application started successfully!");
        } catch (Exception e) {
            logger.error("Failed to start Task Tracker Application", e);
            throw e;
        }
    }
}
