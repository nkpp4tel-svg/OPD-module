package com.opd.repository;

import com.opd.entity.Patient;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Spring Data JPA repository for {@link Patient} entities.
 */
public interface PatientRepository extends JpaRepository<Patient, Long> {

    List<Patient> findAllByOrderByCreatedAtDesc();

    @Query("""
        SELECT p FROM Patient p
        WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%'))
           OR p.phoneNumber LIKE CONCAT('%', :query, '%')
        ORDER BY p.createdAt DESC
        """)
    List<Patient> searchByNameOrPhone(@Param("query") String query);
}
