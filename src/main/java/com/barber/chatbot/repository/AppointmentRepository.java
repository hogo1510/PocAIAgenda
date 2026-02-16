package com.barber.chatbot.repository;

import com.barber.chatbot.entity.Appointment;
import com.barber.chatbot.entity.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for managing appointments
 */
@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    
    /**
     * Find all appointments for a specific barber on a specific date
     * (ignoring time, just the date part)
     */
    @Query("SELECT a FROM Appointment a WHERE a.barberName = :barberName " +
           "AND DATE(a.appointmentDate) = DATE(:date) " +
           "AND a.status = 'BOOKED' " +
           "ORDER BY a.appointmentDate")
    List<Appointment> findByBarberAndDate(
        @Param("barberName") String barberName, 
        @Param("date") LocalDateTime date
    );
    
    /**
     * Find all appointments for any barber on a specific date
     */
    @Query("SELECT a FROM Appointment a WHERE DATE(a.appointmentDate) = DATE(:date) " +
           "AND a.status = 'BOOKED' " +
           "ORDER BY a.barberName, a.appointmentDate")
    List<Appointment> findByDate(@Param("date") LocalDateTime date);
    
    /**
     * Find appointments that overlap with a given time range for a specific barber
     */
    @Query("SELECT a FROM Appointment a WHERE a.barberName = :barberName " +
           "AND a.status = 'BOOKED' " +
           "AND a.appointmentDate < :endTime " +
           "AND FUNCTION('TIMESTAMPADD', MINUTE, a.durationMinutes, a.appointmentDate) > :startTime")
    List<Appointment> findOverlappingAppointments(
        @Param("barberName") String barberName,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );
    
    /**
     * Find all booked appointments for a barber
     */
    List<Appointment> findByBarberNameAndStatusOrderByAppointmentDate(
        String barberName, 
        AppointmentStatus status
    );
    
    /**
     * Check if a barber has any appointments in a specific time slot
     */
    @Query("SELECT COUNT(a) > 0 FROM Appointment a WHERE a.barberName = :barberName " +
           "AND a.status = 'BOOKED' " +
           "AND a.appointmentDate < :endTime " +
           "AND FUNCTION('TIMESTAMPADD', MINUTE, a.durationMinutes, a.appointmentDate) > :startTime")
    boolean hasOverlappingAppointment(
        @Param("barberName") String barberName,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );
}
