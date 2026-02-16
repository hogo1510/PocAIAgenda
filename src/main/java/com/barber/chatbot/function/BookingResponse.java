package com.barber.chatbot.function;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response model for booking request
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingResponse {
    
    private boolean success;
    private String message;
    private Long appointmentId;
    private String appointmentDetails;
}
