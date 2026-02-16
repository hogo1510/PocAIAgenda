package com.barber.chatbot.controller;

import com.barber.chatbot.dto.AppointmentDTO;
import com.barber.chatbot.entity.Appointment;
import com.barber.chatbot.entity.AppointmentStatus;
import com.barber.chatbot.repository.AppointmentRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * REST Controller for direct appointment management (for testing/admin)
 */
@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
@Tag(name = "Appointments", description = "Direct appointment management endpoints (for testing)")
public class AppointmentController {
    
    private final AppointmentRepository appointmentRepository;
    
    /**
     * Get all appointments
     */
    @GetMapping
    @Operation(summary = "Get all appointments", description = "Retrieve all appointments from the database")
    public ResponseEntity<List<AppointmentDTO>> getAllAppointments() {
        List<AppointmentDTO> appointments = appointmentRepository.findAll().stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(appointments);
    }
    
    /**
     * Get appointments for a specific barber
     */
    @GetMapping("/barber/{barberName}")
    @Operation(summary = "Get appointments by barber", description = "Get all booked appointments for a specific barber")
    public ResponseEntity<List<AppointmentDTO>> getAppointmentsByBarber(
            @PathVariable String barberName) {
        
        List<AppointmentDTO> appointments = appointmentRepository
            .findByBarberNameAndStatusOrderByAppointmentDate(barberName, AppointmentStatus.BOOKED)
            .stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(appointments);
    }
    
    /**
     * Get appointment by ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get appointment by ID", description = "Retrieve a specific appointment by its ID")
    public ResponseEntity<AppointmentDTO> getAppointment(@PathVariable Long id) {
        return appointmentRepository.findById(id)
            .map(this::toDTO)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Delete appointment (cancel)
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Cancel appointment", description = "Cancel an appointment by ID")
    public ResponseEntity<Void> cancelAppointment(@PathVariable Long id) {
        return appointmentRepository.findById(id)
            .map(appointment -> {
                appointment.setStatus(AppointmentStatus.CANCELLED);
                appointmentRepository.save(appointment);
                return ResponseEntity.ok().<Void>build();
            })
            .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Convert entity to DTO
     */
    private AppointmentDTO toDTO(Appointment appointment) {
        return AppointmentDTO.builder()
            .id(appointment.getId())
            .barberName(appointment.getBarberName())
            .appointmentDate(appointment.getAppointmentDate())
            .clientName(appointment.getClientName())
            .durationMinutes(appointment.getDurationMinutes())
            .status(appointment.getStatus().name())
            .build();
    }
}
