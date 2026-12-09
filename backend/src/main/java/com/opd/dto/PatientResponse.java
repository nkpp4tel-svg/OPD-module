package com.opd.dto;

import com.opd.entity.Patient;
import java.time.LocalDateTime;

/**
 * Response DTO representing a registered OPD patient.
 */
public record PatientResponse(
    Long id,
    String name,
    String gender,
    Integer age,
    String phoneNumber,
    LocalDateTime createdAt
) {
    public static PatientResponse from(Patient patient) {
        return new PatientResponse(
            patient.getId(),
            patient.getName(),
            patient.getGender(),
            patient.getAge(),
            patient.getPhoneNumber(),
            patient.getCreatedAt()
        );
    }
}
