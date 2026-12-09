package com.opd.service;

import com.opd.dto.AppointmentRequest;
import com.opd.dto.AppointmentResponse;
import com.opd.entity.Appointment;
import com.opd.entity.AppointmentStatus;
import com.opd.entity.Doctor;
import com.opd.entity.Patient;
import com.opd.exception.ConflictException;
import com.opd.exception.ResourceNotFoundException;
import com.opd.repository.AppointmentRepository;
import com.opd.repository.DoctorRepository;
import com.opd.repository.PatientRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business logic for booking and listing OPD appointments.
 */
@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    public AppointmentService(
        AppointmentRepository appointmentRepository,
        PatientRepository patientRepository,
        DoctorRepository doctorRepository
    ) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
    }

    @Transactional
    public AppointmentResponse book(AppointmentRequest request) {
        Patient patient = patientRepository.findById(request.patientId())
            .orElseThrow(() -> new ResourceNotFoundException(
                "Patient not found with id: " + request.patientId()
            ));

        Appointment appointment = new Appointment(
            patient,
            request.doctorName().trim(),
            request.appointmentDateTime()
        );
        Appointment saved = appointmentRepository.save(appointment);
        return AppointmentResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getTodayAppointments() {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();
        return appointmentRepository.findAppointmentsBetween(startOfDay, endOfDay)
            .stream()
            .map(AppointmentResponse::from)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getAllAppointments() {
        return appointmentRepository.findAllWithPatientOrderByDateDesc()
            .stream()
            .map(AppointmentResponse::from)
            .toList();
    }

    @Transactional(readOnly = true)
    public AppointmentResponse getById(Long id) {
        Appointment appointment = appointmentRepository.findByIdWithPatient(id)
            .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));
        return AppointmentResponse.from(appointment);
    }

    @Transactional
    public AppointmentResponse cancel(Long id) {
        Appointment appointment = appointmentRepository.findByIdWithPatient(id)
            .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));
        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new ConflictException("Completed appointments cannot be cancelled");
        }
        appointment.setStatus(AppointmentStatus.CANCELLED);
        return AppointmentResponse.from(appointmentRepository.save(appointment));
    }

    @Transactional(readOnly = true)
    public List<String> getAvailableDoctors() {
        return doctorRepository.findAllByOrderByNameAsc()
            .stream()
            .map(Doctor::getDisplayName)
            .toList();
    }
}
