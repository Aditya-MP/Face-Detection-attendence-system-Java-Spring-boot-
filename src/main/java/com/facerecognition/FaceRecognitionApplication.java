package com.facerecognition;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.context.ServletWebServerApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class FaceRecognitionApplication {
    public static void main(String[] args) {
        // Add shutdown hook to clean up port
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\n\ud83d\udd04 Application shutting down - Port will be available for reuse");
        }));
        
        ConfigurableApplicationContext context = SpringApplication.run(FaceRecognitionApplication.class, args);
        
        if (context instanceof ServletWebServerApplicationContext) {
            ServletWebServerApplicationContext webContext = (ServletWebServerApplicationContext) context;
            int port = webContext.getWebServer().getPort();
            System.out.println("\n\n" + "=".repeat(60));
            System.out.println("🚀 APPLICATION STARTED SUCCESSFULLY!");
            System.out.println("📱 Open your browser and go to:");
            System.out.println("🔗 http://localhost:" + port);
            System.out.println("📝 Press Ctrl+C to stop the application");
            System.out.println("=".repeat(60) + "\n");
        }
    }
}