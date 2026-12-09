package com.opd.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request payload for registering a new OPD patient.
 */
public record PatientRequest(
    @NotBlank(message = "Patient name is required")
    @Size(max = 120, message = "Patient name must be at most 120 characters")
    String name,

    @NotBlank(message = "Gender is required")
    @Size(max = 20, message = "Gender must be at most 20 characters")
    String gender,

    @NotNull(message = "Age is required")
    @Min(value = 0, message = "Age cannot be negative")
    @Max(value = 150, message = "Age must be realistic (0-150)")
    Integer age,

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[0-9+\\-\\s]{7,20}$", message = "Phone number must be 7-20 digits or + - characters")
    String phoneNumber
) {
}
