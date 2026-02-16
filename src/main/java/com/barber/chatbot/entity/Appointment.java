package com.barber.chatbot.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entity representing a barber appointment.
 * Business rules:
 * - Appointments can only be Monday-Friday, 9:00-18:00
 * - Duration minimum 15 minutes, typically 30 minutes
 * - End time (start + duration) must be before 18:00
 */
@Entity
@Table(name = "appointment", indexes = {
    @Index(name = "idx_barber_date", columnList = "barber_name, appointment_date"),
    @Index(name = "idx_date", columnList = "appointment_date")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Appointment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Barber name is required")
    @Column(name = "barber_name", nullable = false, length = 100)
    private String barberName;
    
    @NotNull(message = "Appointment date is required")
    @Column(name = "appointment_date", nullable = false)
    private LocalDateTime appointmentDate;
    
    @NotBlank(message = "Client name is required")
    @Column(name = "client_name", nullable = false, length = 200)
    private String clientName;
    
    @Min(value = 15, message = "Duration must be at least 15 minutes")
    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private AppointmentStatus status;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = AppointmentStatus.BOOKED;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    /**
     * Calculate the end time of this appointment
     */
    public LocalDateTime getEndTime() {
        return appointmentDate.plusMinutes(durationMinutes);
    }
    
    /**
     * Check if this appointment overlaps with another time slot
     */
    public boolean overlapsWith(LocalDateTime otherStart, LocalDateTime otherEnd) {
        LocalDateTime thisEnd = getEndTime();
        return !(thisEnd.isBefore(otherStart) || thisEnd.isEqual(otherStart) ||
                 appointmentDate.isAfter(otherEnd) || appointmentDate.isEqual(otherEnd));
    }
}
