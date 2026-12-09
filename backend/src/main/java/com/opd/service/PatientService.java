package com.opd.service;

import com.opd.dto.PatientRequest;
import com.opd.dto.PatientResponse;
import com.opd.entity.Patient;
import com.opd.exception.ResourceNotFoundException;
import com.opd.repository.PatientRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business logic for OPD patient registration, listing, and search.
 */
@Service
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @Transactional
    public PatientResponse register(PatientRequest request) {
        Patient patient = new Patient(
            request.name().trim(),
            request.gender().trim(),
            request.age(),
            request.phoneNumber().trim()
        );
        Patient saved = patientRepository.save(patient);
        return PatientResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<PatientResponse> listOrSearch(String search) {
        List<Patient> patients;
        if (search == null || search.isBlank()) {
            patients = patientRepository.findAllByOrderByCreatedAtDesc();
        } else {
            patients = patientRepository.searchByNameOrPhone(search.trim());
        }
        return patients.stream().map(PatientResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public PatientResponse getById(Long id) {
        Patient patient = patientRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + id));
        return PatientResponse.from(patient);
    }
}
