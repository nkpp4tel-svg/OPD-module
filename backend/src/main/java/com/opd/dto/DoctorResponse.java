package com.opd.dto;

import com.opd.entity.Doctor;
import java.time.LocalDateTime;

/**
 * Response DTO representing an OPD doctor.
 */
public record DoctorResponse(
    Long id,
    String name,
    String specialization,
    String displayName,
    LocalDateTime createdAt
) {
    public static DoctorResponse from(Doctor doctor) {
        return new DoctorResponse(
            doctor.getId(),
            doctor.getName(),
            doctor.getSpecialization(),
            doctor.getDisplayName(),
            doctor.getCreatedAt()
        );
    }
}
