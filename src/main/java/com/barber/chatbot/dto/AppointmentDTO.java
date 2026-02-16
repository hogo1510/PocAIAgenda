package com.barber.chatbot.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for appointment information
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointmentDTO {
    
    private Long id;
    private String barberName;
    private LocalDateTime appointmentDate;
    private String clientName;
    private Integer durationMinutes;
    private String status;
}
