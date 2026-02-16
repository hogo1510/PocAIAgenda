package com.barber.chatbot.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI/Swagger configuration for API documentation
 */
@Configuration
public class OpenApiConfig {
    
    @Bean
    public OpenAPI barberChatbotOpenAPI() {
        Server localServer = new Server();
        localServer.setUrl("http://localhost:8080");
        localServer.setDescription("Local development server");
        
        Contact contact = new Contact();
        contact.setName("Barber Shop");
        contact.setEmail("info@barbershop.nl");
        
        Info info = new Info()
            .title("Barber AI Chatbot API")
            .version("1.0.0")
            .description("AI-powered appointment booking chatbot for barbershop. " +
                        "Uses Groq AI (Llama3-70B) for natural language processing.")
            .contact(contact)
            .license(new License().name("MIT License"));
        
        return new OpenAPI()
            .info(info)
            .servers(List.of(localServer));
    }
}
