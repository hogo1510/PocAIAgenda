package com.barber.chatbot.function;

import com.barber.chatbot.entity.Appointment;
import com.barber.chatbot.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.function.Function;

/**
 * AI Functions for Spring AI function calling integration
 * These functions allow the AI to check availability and book appointments
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
public class AppointmentFunctions {
    
    private final AppointmentService appointmentService;
    
    /**
     * Function to check appointment availability
     */
    @Bean
    @Description("Check if a time slot is available for a barber. " +
                "barberName MUST be exactly 'Jan', 'Piet', or 'Klaas' (case-sensitive), or 'any' to check all barbers. " +
                "Returns availability status and alternatives if not available.")
    public Function<CheckAvailabilityRequest, AvailabilityResponse> checkAvailability() {
        return request -> {
            log.info("AI function called: checkAvailability with request: {}", request);
            
            try {
                LocalDateTime dateTime = parseDateTime(request.dateTime());
                int duration = request.durationMinutes() != null ? request.durationMinutes() : 30;
                
                // Check if specific barber or any barber
                if ("any".equalsIgnoreCase(request.barberName())) {
                    return checkAnyBarberAvailability(dateTime, duration);
                } else {
                    return checkSpecificBarberAvailability(
                        request.barberName(), dateTime, duration
                    );
                }
                
            } catch (DateTimeParseException e) {
                log.error("Failed to parse datetime: {}", request.dateTime(), e);
                return AvailabilityResponse.builder()
                    .available(false)
                    .message("Invalid date/time format. Please use ISO format like '2026-02-19T14:00:00'")
                    .build();
            } catch (Exception e) {
                log.error("Error checking availability", e);
                return AvailabilityResponse.builder()
                    .available(false)
                    .message("Error checking availability: " + e.getMessage())
                    .build();
            }
        };
    }
    
    /**
     * Function to book an appointment
     */
    @Bean
    @Description("Book an appointment for a client with a specific barber at a specific time. " +
                "barberName MUST be exactly 'Jan', 'Piet', or 'Klaas' (case-sensitive). " +
                "Only call this after confirming availability with checkAvailability function. " +
                "Returns booking confirmation with appointment ID.")
    public Function<BookAppointmentRequest, BookingResponse> bookAppointment() {
        return request -> {
            log.info("AI function called: bookAppointment with request: {}", request);
            
            try {
                LocalDateTime dateTime = parseDateTime(request.dateTime());
                int duration = request.durationMinutes() != null ? request.durationMinutes() : 30;
                
                // Book the appointment
                Appointment appointment = appointmentService.bookAppointment(
                    request.barberName(),
                    dateTime,
                    request.clientName(),
                    duration
                );
                
                String details = appointmentService.formatAppointmentDetails(appointment);
                
                return BookingResponse.builder()
                    .success(true)
                    .message("Appointment successfully booked!")
                    .appointmentId(appointment.getId())
                    .appointmentDetails(details)
                    .build();
                
            } catch (IllegalArgumentException e) {
                log.error("Invalid booking request", e);
                return BookingResponse.builder()
                    .success(false)
                    .message("Invalid request: " + e.getMessage())
                    .build();
                    
            } catch (IllegalStateException e) {
                log.error("Booking failed - slot not available", e);
                return BookingResponse.builder()
                    .success(false)
                    .message("Time slot is no longer available. Please check availability again.")
                    .build();
                    
            } catch (Exception e) {
                log.error("Error booking appointment", e);
                return BookingResponse.builder()
                    .success(false)
                    .message("Failed to book appointment: " + e.getMessage())
                    .build();
            }
        };
    }
    
    /**
     * Check availability for a specific barber
     */
    private AvailabilityResponse checkSpecificBarberAvailability(
            String barberName, LocalDateTime dateTime, int duration) {
        
        boolean available = appointmentService.isSlotAvailable(barberName, dateTime, duration);
        
        if (available) {
            return AvailabilityResponse.builder()
                .available(true)
                .message(String.format("%s is available at %s for %d minutes", 
                    barberName, formatDateTime(dateTime), duration))
                .build();
        } else {
            // Find next available slot for this barber
            LocalDateTime nextSlot = appointmentService.findNextAvailableSlot(
                barberName, dateTime, duration
            );
            
            // Also check other barbers at the requested time
            List<String> alternativeBarbers = appointmentService.findAvailableBarbers(
                dateTime, duration
            );
            alternativeBarbers.remove(barberName); // Remove requested barber from alternatives
            
            String message = String.format("%s is not available at %s", 
                barberName, formatDateTime(dateTime));
            
            return AvailabilityResponse.builder()
                .available(false)
                .message(message)
                .nextAvailableSlot(nextSlot != null ? formatDateTime(nextSlot) : null)
                .alternativeBarbers(alternativeBarbers.isEmpty() ? null : alternativeBarbers)
                .build();
        }
    }
    
    /**
     * Check availability for any barber
     */
    private AvailabilityResponse checkAnyBarberAvailability(
            LocalDateTime dateTime, int duration) {
        
        List<String> availableBarbers = appointmentService.findAvailableBarbers(
            dateTime, duration
        );
        
        if (!availableBarbers.isEmpty()) {
            return AvailabilityResponse.builder()
                .available(true)
                .message(String.format("Available barbers at %s: %s", 
                    formatDateTime(dateTime), String.join(", ", availableBarbers)))
                .alternativeBarbers(availableBarbers)
                .build();
        } else {
            // Try to find next available slot with any barber
            LocalDateTime nextSlot = null;
            for (String barber : appointmentService.getAvailableBarbers()) {
                LocalDateTime slot = appointmentService.findNextAvailableSlot(
                    barber, dateTime, duration
                );
                if (slot != null && (nextSlot == null || slot.isBefore(nextSlot))) {
                    nextSlot = slot;
                }
            }
            
            return AvailabilityResponse.builder()
                .available(false)
                .message(String.format("No barbers available at %s", formatDateTime(dateTime)))
                .nextAvailableSlot(nextSlot != null ? formatDateTime(nextSlot) : null)
                .build();
        }
    }
    
    /**
     * Parse datetime string to LocalDateTime
     */
    private LocalDateTime parseDateTime(String dateTimeStr) {
        return LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }
    
    /**
     * Format LocalDateTime for display
     */
    private String formatDateTime(LocalDateTime dateTime) {
        return dateTime.format(DateTimeFormatter.ofPattern("EEEE, MMMM d 'at' HH:mm"));
    }
}
