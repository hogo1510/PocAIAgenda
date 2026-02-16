package com.barber.chatbot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Spring Boot Application for Barber AI Chatbot
 * 
 * Features:
 * - AI-powered appointment booking via natural language
 * - Groq AI (Llama3-70B) integration
 * - H2 in-memory database
 * - RESTful API with OpenAPI documentation
 * - Function calling for database operations
 * 
 * Access points:
 * - API: http://localhost:8080/api/chat
 * - Swagger UI: http://localhost:8080/swagger-ui.html
 * - H2 Console: http://localhost:8080/h2-console
 */
@SpringBootApplication
public class BarberChatbotApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(BarberChatbotApplication.class, args);
    }
}
