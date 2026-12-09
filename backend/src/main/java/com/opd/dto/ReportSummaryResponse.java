package com.opd.dto;

import java.util.List;

/**
 * Aggregated OPD summary report DTO for sample reporting.
 */
public record ReportSummaryResponse(
    long totalPatients,
    long todayAppointments,
    long todayScheduled,
    long todayCompleted,
    long totalCompletedConsultations,
    List<DoctorSummary> doctorSummaries,
    List<ConsultationResponse> recentConsultations
) {
    public record DoctorSummary(
        String doctorName,
        long totalAppointments,
        long completedAppointments,
        long scheduledAppointments
    ) {
    }
}
