package com.barber.chatbot.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for chat interaction
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatResponse {
    
    private String response;
    
    private boolean booked;
    
    private Long appointmentId;
    
    /**
     * Create a simple text response without booking
     */
    public static ChatResponse text(String message) {
        return ChatResponse.builder()
            .response(message)
            .booked(false)
            .build();
    }
    
    /**
     * Create a response with successful booking
     */
    public static ChatResponse booked(String message, Long appointmentId) {
        return ChatResponse.builder()
            .response(message)
            .booked(true)
            .appointmentId(appointmentId)
            .build();
    }
}
