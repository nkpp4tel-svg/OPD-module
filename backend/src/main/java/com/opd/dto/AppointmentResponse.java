package com.opd.dto;

import com.opd.entity.Appointment;
import com.opd.entity.AppointmentStatus;
import com.opd.entity.Patient;
import java.time.LocalDateTime;

/**
 * Response DTO representing an OPD appointment with patient summary details.
 */
public record AppointmentResponse(
    Long id,
    Long patientId,
    String patientName,
    String patientGender,
    Integer patientAge,
    String patientPhone,
    String doctorName,
    LocalDateTime appointmentDateTime,
    AppointmentStatus status,
    LocalDateTime createdAt
) {
    public static AppointmentResponse from(Appointment appointment) {
        Patient p = appointment.getPatient();
        return new AppointmentResponse(
            appointment.getId(),
            p.getId(),
            p.getName(),
            p.getGender(),
            p.getAge(),
            p.getPhoneNumber(),
            appointment.getDoctorName(),
            appointment.getAppointmentDateTime(),
            appointment.getStatus(),
            appointment.getCreatedAt()
        );
    }
}
