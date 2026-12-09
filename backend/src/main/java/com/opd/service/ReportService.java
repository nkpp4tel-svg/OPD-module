package com.opd.service;

import com.opd.dto.ConsultationResponse;
import com.opd.dto.ReportSummaryResponse;
import com.opd.dto.ReportSummaryResponse.DoctorSummary;
import com.opd.entity.Appointment;
import com.opd.entity.AppointmentStatus;
import com.opd.repository.AppointmentRepository;
import com.opd.repository.ConsultationRepository;
import com.opd.repository.PatientRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Aggregates OPD operational metrics for the Sample Reports view.
 */
@Service
public class ReportService {

    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;
    private final ConsultationRepository consultationRepository;

    public ReportService(
        PatientRepository patientRepository,
        AppointmentRepository appointmentRepository,
        ConsultationRepository consultationRepository
    ) {
        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
        this.consultationRepository = consultationRepository;
    }

    @Transactional(readOnly = true)
    public ReportSummaryResponse getSummaryReport() {
        long totalPatients = patientRepository.count();

        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();

        long todayAppointments = appointmentRepository
            .countByAppointmentDateTimeGreaterThanEqualAndAppointmentDateTimeLessThan(startOfDay, endOfDay);
        long todayScheduled = appointmentRepository
            .countByAppointmentDateTimeGreaterThanEqualAndAppointmentDateTimeLessThanAndStatus(
                startOfDay,
                endOfDay,
                AppointmentStatus.SCHEDULED
            );
        long todayCompleted = appointmentRepository
            .countByAppointmentDateTimeGreaterThanEqualAndAppointmentDateTimeLessThanAndStatus(
                startOfDay,
                endOfDay,
                AppointmentStatus.COMPLETED
            );
        long totalCompletedConsultations = appointmentRepository.countByStatus(AppointmentStatus.COMPLETED);

        List<Appointment> allAppointments = appointmentRepository.findAllWithPatientOrderByDateDesc();
        List<DoctorSummary> doctorSummaries = buildDoctorSummaries(allAppointments);

        List<ConsultationResponse> recentConsultations = consultationRepository
            .findAllWithDetailsOrderByCompletedAtDesc()
            .stream()
            .limit(10)
            .map(ConsultationResponse::from)
            .toList();

        return new ReportSummaryResponse(
            totalPatients,
            todayAppointments,
            todayScheduled,
            todayCompleted,
            totalCompletedConsultations,
            doctorSummaries,
            recentConsultations
        );
    }

    private List<DoctorSummary> buildDoctorSummaries(List<Appointment> appointments) {
        Map<String, long[]> statsByDoctor = new LinkedHashMap<>();
        for (Appointment appointment : appointments) {
            long[] counts = statsByDoctor.computeIfAbsent(appointment.getDoctorName(), k -> new long[3]);
            counts[0]++;
            if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
                counts[1]++;
            } else if (appointment.getStatus() == AppointmentStatus.SCHEDULED) {
                counts[2]++;
            }
        }

        return statsByDoctor.entrySet()
            .stream()
            .map(entry -> new DoctorSummary(
                entry.getKey(),
                entry.getValue()[0],
                entry.getValue()[1],
                entry.getValue()[2]
            ))
            .sorted(Comparator.comparingLong(DoctorSummary::totalAppointments).reversed())
            .toList();
    }
}
