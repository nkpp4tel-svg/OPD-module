package com.opd.service;

import com.opd.dto.DoctorRequest;
import com.opd.dto.DoctorResponse;
import com.opd.entity.Doctor;
import com.opd.exception.ConflictException;
import com.opd.repository.DoctorRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business logic for listing and adding OPD doctors.
 */
@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;

    public DoctorService(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    @Transactional(readOnly = true)
    public List<DoctorResponse> listDoctors() {
        return doctorRepository.findAllByOrderByNameAsc()
            .stream()
            .map(DoctorResponse::from)
            .toList();
    }

    @Transactional
    public DoctorResponse addDoctor(DoctorRequest request) {
        String normalizedName = request.name().trim();
        if (doctorRepository.existsByNameIgnoreCase(normalizedName)) {
            throw new ConflictException("Doctor already exists: " + normalizedName);
        }
        String spec = request.specialization() == null || request.specialization().isBlank()
            ? null
            : request.specialization().trim();

        Doctor saved = doctorRepository.save(new Doctor(normalizedName, spec));
        return DoctorResponse.from(saved);
    }
}
