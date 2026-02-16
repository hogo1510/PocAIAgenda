package com.barber.chatbot.function;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response model for availability check
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AvailabilityResponse {
    
    private boolean available;
    private String message;
    private List<String> alternativeBarbers;
    private String nextAvailableSlot;
}
