package com.barber.chatbot.entity;

/**
 * Status of an appointment
 */
public enum AppointmentStatus {
    BOOKED,      // Appointment is confirmed
    CANCELLED,   // Appointment was cancelled
    COMPLETED,   // Appointment has been completed
    NO_SHOW      // Client didn't show up
}
