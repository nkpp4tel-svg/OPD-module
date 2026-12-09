package com.opd.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request payload for recording doctor vitals and consultation notes and completing an appointment.
 */
public record ConsultationRequest(
    @NotNull(message = "Appointment ID is required")
    Long appointmentId,

    @NotBlank(message = "Blood pressure is required")
    @Size(max = 30, message = "Blood pressure must be at most 30 characters")
    String bloodPressure,

    @NotBlank(message = "Temperature is required")
    @Size(max = 30, message = "Temperature must be at most 30 characters")
    String temperature,

    @Min(value = 20, message = "Pulse rate must be at least 20 bpm")
    @Max(value = 250, message = "Pulse rate must be at most 250 bpm")
    Integer pulseRate,

    @NotBlank(message = "Consultation notes are required")
    @Size(max = 1000, message = "Notes must be at most 1000 characters")
    String notes
) {
}
