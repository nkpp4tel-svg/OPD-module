package com.opd.repository;

import com.opd.entity.Doctor;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA repository for {@link Doctor} entities.
 */
public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    List<Doctor> findAllByOrderByNameAsc();

    boolean existsByNameIgnoreCase(String name);
}
