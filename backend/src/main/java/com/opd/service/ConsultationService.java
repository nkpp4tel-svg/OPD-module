package com.opd.service;

import com.opd.dto.ConsultationRequest;
import com.opd.dto.ConsultationResponse;
import com.opd.entity.Appointment;
import com.opd.entity.AppointmentStatus;
import com.opd.entity.Consultation;
import com.opd.exception.ConflictException;
import com.opd.exception.ResourceNotFoundException;
import com.opd.repository.AppointmentRepository;
import com.opd.repository.ConsultationRepository;
import com.opd.repository.PatientRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business logic for recording doctor consultation vitals/notes and querying patient consultation history.
 */
@Service
public class ConsultationService {

    private final ConsultationRepository consultationRepository;
    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;

    public ConsultationService(
        ConsultationRepository consultationRepository,
        AppointmentRepository appointmentRepository,
        PatientRepository patientRepository
    ) {
        this.consultationRepository = consultationRepository;
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
    }

    @Transactional
    public ConsultationResponse completeConsultation(ConsultationRequest request) {
        Appointment appointment = appointmentRepository.findByIdWithPatient(request.appointmentId())
            .orElseThrow(() -> new ResourceNotFoundException(
                "Appointment not found with id: " + request.appointmentId()
            ));

        if (appointment.getStatus() == AppointmentStatus.COMPLETED
            || consultationRepository.existsByAppointmentId(appointment.getId())) {
            throw new ConflictException("Consultation is already completed for appointment id: " + appointment.getId());
        }
        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new ConflictException("Cannot complete consultation for a cancelled appointment");
        }

        Consultation consultation = new Consultation(
            appointment,
            request.bloodPressure().trim(),
            request.temperature().trim(),
            request.pulseRate(),
            request.notes().trim()
        );

        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointmentRepository.save(appointment);
        Consultation saved = consultationRepository.save(consultation);
        return ConsultationResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<ConsultationResponse> getCompletedByPatient(Long patientId) {
        if (!patientRepository.existsById(patientId)) {
            throw new ResourceNotFoundException("Patient not found with id: " + patientId);
        }
        return consultationRepository.findCompletedByPatientId(patientId)
            .stream()
            .map(ConsultationResponse::from)
            .toList();
    }

    @Transactional(readOnly = true)
    public ConsultationResponse getByAppointmentId(Long appointmentId) {
        Consultation consultation = consultationRepository.findByAppointmentIdWithDetails(appointmentId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Consultation not found for appointment id: " + appointmentId
            ));
        return ConsultationResponse.from(consultation);
    }
}
