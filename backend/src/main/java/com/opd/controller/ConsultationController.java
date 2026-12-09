package com.opd.controller;

import com.opd.dto.ConsultationRequest;
import com.opd.dto.ConsultationResponse;
import com.opd.service.ConsultationService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for recording Doctor Consultation Summaries and viewing completed consultations per patient.
 */
@RestController
@RequestMapping("/api/consultations")
public class ConsultationController {

    private final ConsultationService consultationService;

    public ConsultationController(ConsultationService consultationService) {
        this.consultationService = consultationService;
    }

    @PostMapping
    public ResponseEntity<ConsultationResponse> completeConsultation(
        @Valid @RequestBody ConsultationRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(consultationService.completeConsultation(request));
    }

    @GetMapping("/patient/{patientId}")
    public List<ConsultationResponse> getPatientCompletedConsultations(@PathVariable Long patientId) {
        return consultationService.getCompletedByPatient(patientId);
    }

    @GetMapping("/appointment/{appointmentId}")
    public ConsultationResponse getConsultationByAppointment(@PathVariable Long appointmentId) {
        return consultationService.getByAppointmentId(appointmentId);
    }
}
