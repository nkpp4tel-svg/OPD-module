package com.opd.repository;

import com.opd.entity.Appointment;
import com.opd.entity.AppointmentStatus;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Spring Data JPA repository for {@link Appointment} entities.
 */
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    @Query("""
        SELECT a FROM Appointment a
        JOIN FETCH a.patient
        WHERE a.id = :id
        """)
    Optional<Appointment> findByIdWithPatient(@Param("id") Long id);

    @Query("""
        SELECT a FROM Appointment a
        JOIN FETCH a.patient
        WHERE a.appointmentDateTime >= :startOfDay
          AND a.appointmentDateTime < :endOfDay
        ORDER BY a.appointmentDateTime ASC
        """)
    List<Appointment> findAppointmentsBetween(
        @Param("startOfDay") LocalDateTime startOfDay,
        @Param("endOfDay") LocalDateTime endOfDay
    );

    @Query("""
        SELECT a FROM Appointment a
        JOIN FETCH a.patient
        ORDER BY a.appointmentDateTime DESC
        """)
    List<Appointment> findAllWithPatientOrderByDateDesc();

    @Query("""
        SELECT a FROM Appointment a
        JOIN FETCH a.patient p
        WHERE p.id = :patientId
        ORDER BY a.appointmentDateTime DESC
        """)
    List<Appointment> findByPatientIdWithPatient(@Param("patientId") Long patientId);

    long countByAppointmentDateTimeGreaterThanEqualAndAppointmentDateTimeLessThan(
        LocalDateTime start,
        LocalDateTime end
    );

    long countByAppointmentDateTimeGreaterThanEqualAndAppointmentDateTimeLessThanAndStatus(
        LocalDateTime start,
        LocalDateTime end,
        AppointmentStatus status
    );

    long countByStatus(AppointmentStatus status);
}
