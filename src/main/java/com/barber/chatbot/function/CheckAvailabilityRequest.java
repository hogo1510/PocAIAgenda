package com.barber.chatbot.function;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

/**
 * Request model for checking appointment availability
 * Used by AI function calling
 */
public record CheckAvailabilityRequest(
    
    @JsonProperty(required = true)
    @JsonPropertyDescription("Name of the barber - MUST be exactly 'Jan', 'Piet', or 'Klaas' (case-sensitive). Use 'any' if client has no preference")
    String barberName,

    @JsonProperty(required = true)
    @JsonPropertyDescription("Date and time in ISO format (e.g., '2026-02-19T14:00:00')")
    String dateTime,
    
    @JsonProperty(required = true)
    @JsonPropertyDescription("Duration in minutes (default 30)")
    Integer durationMinutes
) {
}
