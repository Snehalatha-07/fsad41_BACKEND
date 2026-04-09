package com.workshop.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import java.io.File;

@SpringBootApplication
public class WorkshopBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(WorkshopBackendApplication.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void openVSCode() {
        try {
            String projectPath = new File(".").getAbsolutePath();
            ProcessBuilder pb = new ProcessBuilder("cmd", "/c", "code", projectPath);
            pb.inheritIO();
            pb.start();
        } catch (Exception e) {
            System.out.println("Could not open VS Code: " + e.getMessage());
        }
    }
}
