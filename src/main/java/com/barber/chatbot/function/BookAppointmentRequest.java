package com.barber.chatbot.function;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

/**
 * Request model for booking an appointment
 * Used by AI function calling
 */
public record BookAppointmentRequest(
    
    @JsonProperty(required = true)
    @JsonPropertyDescription("Name of the barber (John, Marie, or Alex)")
    String barberName,
    
    @JsonProperty(required = true)
    @JsonPropertyDescription("Date and time in ISO format (e.g., '2025-02-19T14:00:00')")
    String dateTime,
    
    @JsonProperty(required = true)
    @JsonPropertyDescription("Client's full name")
    String clientName,
    
    @JsonProperty(required = true)
    @JsonPropertyDescription("Duration in minutes (default 30)")
    Integer durationMinutes
) {
}
