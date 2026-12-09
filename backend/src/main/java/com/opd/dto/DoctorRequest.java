package com.opd.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request payload for adding a new OPD doctor.
 */
public record DoctorRequest(
    @NotBlank(message = "Doctor name is required")
    @Size(max = 100, message = "Doctor name must be at most 100 characters")
    String name,

    @Size(max = 100, message = "Specialization must be at most 100 characters")
    String specialization
) {
}
