package com.barber.chatbot.service;

import com.barber.chatbot.entity.Appointment;
import com.barber.chatbot.entity.AppointmentStatus;
import com.barber.chatbot.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Service handling appointment business logic
 * Business rules:
 * - Operating hours: Monday-Friday, 9:00-18:00
 * - No overlapping appointments for the same barber
 * - Minimum duration 15 minutes, default 30 minutes
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentService {
    
    private final AppointmentRepository appointmentRepository;
    
    private static final LocalTime OPENING_TIME = LocalTime.of(9, 0);
    private static final LocalTime CLOSING_TIME = LocalTime.of(18, 0);
    private static final List<String> AVAILABLE_BARBERS = Arrays.asList("John", "Marie", "Alex");
    private static final int DEFAULT_DURATION = 30;
    
    /**
     * Check if a time slot is available for a barber
     */
    @Transactional(readOnly = true)
    public boolean isSlotAvailable(String barberName, LocalDateTime startTime, int durationMinutes) {
        log.debug("Checking availability for {} at {} for {} minutes", 
                  barberName, startTime, durationMinutes);
        
        // Validate business hours
        if (!isWithinBusinessHours(startTime, durationMinutes)) {
            log.debug("Slot outside business hours");
            return false;
        }
        
        LocalDateTime endTime = startTime.plusMinutes(durationMinutes);
        
        // Check for overlaps
        boolean hasOverlap = appointmentRepository.hasOverlappingAppointment(
            barberName, startTime, endTime
        );
        
        log.debug("Overlap check result: {}", hasOverlap);
        return !hasOverlap;
    }
    
    /**
     * Book an appointment
     */
    @Transactional
    public Appointment bookAppointment(String barberName, LocalDateTime startTime, 
                                      String clientName, int durationMinutes) {
        log.info("Attempting to book appointment: {} with {} at {} for {} minutes",
                 clientName, barberName, startTime, durationMinutes);
        
        // Validate
        if (!isValidBarber(barberName)) {
            throw new IllegalArgumentException("Unknown barber: " + barberName);
        }
        
        if (!isWithinBusinessHours(startTime, durationMinutes)) {
            throw new IllegalArgumentException("Appointment time outside business hours");
        }
        
        if (!isSlotAvailable(barberName, startTime, durationMinutes)) {
            throw new IllegalStateException("Time slot not available");
        }
        
        // Create appointment
        Appointment appointment = Appointment.builder()
            .barberName(barberName)
            .appointmentDate(startTime)
            .clientName(clientName)
            .durationMinutes(durationMinutes)
            .status(AppointmentStatus.BOOKED)
            .build();
        
        Appointment saved = appointmentRepository.save(appointment);
        log.info("Appointment booked successfully with ID: {}", saved.getId());
        
        return saved;
    }
    
    /**
     * Find next available slot for a specific barber
     */
    @Transactional(readOnly = true)
    public LocalDateTime findNextAvailableSlot(String barberName, LocalDateTime preferredTime, 
                                               int durationMinutes) {
        log.debug("Finding next available slot for {} near {}", barberName, preferredTime);
        
        LocalDateTime currentSlot = preferredTime;
        LocalDate startDate = preferredTime.toLocalDate();
        
        // Search up to 7 days ahead
        for (int day = 0; day < 7; day++) {
            LocalDate checkDate = startDate.plusDays(day);
            
            // Skip weekends
            if (checkDate.getDayOfWeek() == DayOfWeek.SATURDAY || 
                checkDate.getDayOfWeek() == DayOfWeek.SUNDAY) {
                continue;
            }
            
            // Check all slots for this day
            LocalDateTime slotTime = LocalDateTime.of(checkDate, OPENING_TIME);
            
            while (slotTime.toLocalTime().isBefore(CLOSING_TIME.minusMinutes(durationMinutes))) {
                if (isSlotAvailable(barberName, slotTime, durationMinutes)) {
                    log.debug("Found available slot: {}", slotTime);
                    return slotTime;
                }
                slotTime = slotTime.plusMinutes(30); // Check every 30 minutes
            }
        }
        
        log.warn("No available slots found for {} in the next 7 days", barberName);
        return null;
    }
    
    /**
     * Find alternative barbers with available slots at the requested time
     */
    @Transactional(readOnly = true)
    public List<String> findAvailableBarbers(LocalDateTime requestedTime, int durationMinutes) {
        log.debug("Finding available barbers at {}", requestedTime);
        
        List<String> available = new ArrayList<>();
        
        for (String barber : AVAILABLE_BARBERS) {
            if (isBarberWorkingOn(barber, requestedTime) && 
                isSlotAvailable(barber, requestedTime, durationMinutes)) {
                available.add(barber);
            }
        }
        
        log.debug("Available barbers: {}", available);
        return available;
    }
    
    /**
     * Get all appointments for a barber on a specific date
     */
    @Transactional(readOnly = true)
    public List<Appointment> getAppointmentsForBarberOnDate(String barberName, LocalDateTime date) {
        return appointmentRepository.findByBarberAndDate(barberName, date);
    }
    
    /**
     * Cancel an appointment
     */
    @Transactional
    public void cancelAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
            .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));
        
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);
        
        log.info("Appointment {} cancelled", appointmentId);
    }
    
    /**
     * Check if a time slot is within business hours
     */
    private boolean isWithinBusinessHours(LocalDateTime startTime, int durationMinutes) {
        DayOfWeek dayOfWeek = startTime.getDayOfWeek();
        
        // Check if it's a weekday
        if (dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY) {
            return false;
        }
        
        LocalTime time = startTime.toLocalTime();
        LocalTime endTime = time.plusMinutes(durationMinutes);
        
        // Check if within 9:00-18:00 and appointment ends before closing
        return !time.isBefore(OPENING_TIME) && 
               !endTime.isAfter(CLOSING_TIME) &&
               endTime.isAfter(time); // Sanity check
    }
    
    /**
     * Check if a barber works on a specific day/time
     * John: Mon-Wed, Marie: Tue-Thu, Alex: Thu-Fri
     */
    private boolean isBarberWorkingOn(String barberName, LocalDateTime dateTime) {
        DayOfWeek day = dateTime.getDayOfWeek();
        
        return switch (barberName) {
            case "John" -> day == DayOfWeek.MONDAY || day == DayOfWeek.TUESDAY || 
                          day == DayOfWeek.WEDNESDAY;
            case "Marie" -> day == DayOfWeek.TUESDAY || day == DayOfWeek.WEDNESDAY || 
                           day == DayOfWeek.THURSDAY;
            case "Alex" -> day == DayOfWeek.THURSDAY || day == DayOfWeek.FRIDAY;
            default -> false;
        };
    }
    
    /**
     * Validate if barber exists
     */
    private boolean isValidBarber(String barberName) {
        return AVAILABLE_BARBERS.stream()
            .anyMatch(b -> b.equalsIgnoreCase(barberName));
    }
    
    /**
     * Get list of available barbers
     */
    public List<String> getAvailableBarbers() {
        return new ArrayList<>(AVAILABLE_BARBERS);
    }
    
    /**
     * Format appointment details for display
     */
    public String formatAppointmentDetails(Appointment appointment) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE, MMMM d 'at' HH:mm");
        return String.format("Appointment with %s on %s for %d minutes",
            appointment.getBarberName(),
            appointment.getAppointmentDate().format(formatter),
            appointment.getDurationMinutes());
    }
}
