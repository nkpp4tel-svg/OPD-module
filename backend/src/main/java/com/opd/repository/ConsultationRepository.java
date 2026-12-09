package com.opd.repository;

import com.opd.entity.Consultation;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Spring Data JPA repository for {@link Consultation} entities.
 */
public interface ConsultationRepository extends JpaRepository<Consultation, Long> {

    boolean existsByAppointmentId(Long appointmentId);

    @Query("""
        SELECT c FROM Consultation c
        JOIN FETCH c.appointment a
        JOIN FETCH a.patient p
        WHERE a.id = :appointmentId
        """)
    Optional<Consultation> findByAppointmentIdWithDetails(@Param("appointmentId") Long appointmentId);

    @Query("""
        SELECT c FROM Consultation c
        JOIN FETCH c.appointment a
        JOIN FETCH a.patient p
        WHERE p.id = :patientId
          AND a.status = com.opd.entity.AppointmentStatus.COMPLETED
        ORDER BY c.completedAt DESC
        """)
    List<Consultation> findCompletedByPatientId(@Param("patientId") Long patientId);

    @Query("""
        SELECT c FROM Consultation c
        JOIN FETCH c.appointment a
        JOIN FETCH a.patient p
        ORDER BY c.completedAt DESC
        """)
    List<Consultation> findAllWithDetailsOrderByCompletedAtDesc();
}
