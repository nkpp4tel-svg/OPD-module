package com.opd.dto;

import com.opd.entity.Appointment;
import com.opd.entity.Consultation;
import com.opd.entity.Patient;
import java.time.LocalDateTime;

/**
 * Response DTO representing a completed doctor consultation summary.
 */
public record ConsultationResponse(
    Long id,
    Long appointmentId,
    Long patientId,
    String patientName,
    String patientGender,
    Integer patientAge,
    String patientPhone,
    String doctorName,
    LocalDateTime appointmentDateTime,
    String bloodPressure,
    String temperature,
    Integer pulseRate,
    String notes,
    LocalDateTime completedAt
) {
    public static ConsultationResponse from(Consultation consultation) {
        Appointment a = consultation.getAppointment();
        Patient p = a.getPatient();
        return new ConsultationResponse(
            consultation.getId(),
            a.getId(),
            p.getId(),
            p.getName(),
            p.getGender(),
            p.getAge(),
            p.getPhoneNumber(),
            a.getDoctorName(),
            a.getAppointmentDateTime(),
            consultation.getBloodPressure(),
            consultation.getTemperature(),
            consultation.getPulseRate(),
            consultation.getNotes(),
            consultation.getCompletedAt()
        );
    }
}
