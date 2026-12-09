package com.opd.config;

import com.opd.entity.Appointment;
import com.opd.entity.AppointmentStatus;
import com.opd.entity.Consultation;
import com.opd.entity.Doctor;
import com.opd.entity.Patient;
import com.opd.repository.AppointmentRepository;
import com.opd.repository.ConsultationRepository;
import com.opd.repository.DoctorRepository;
import com.opd.repository.PatientRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Populates demo-ready OPD doctors, patients, today's appointments, and sample completed consultations
 * on startup when the database is empty.
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DataSeeder implements CommandLineRunner {

    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;
    private final ConsultationRepository consultationRepository;

    public DataSeeder(
        DoctorRepository doctorRepository,
        PatientRepository patientRepository,
        AppointmentRepository appointmentRepository,
        ConsultationRepository consultationRepository
    ) {
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
        this.consultationRepository = consultationRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (doctorRepository.count() == 0) {
            doctorRepository.save(new Doctor("Dr. Ananya Rao", "General Medicine"));
            doctorRepository.save(new Doctor("Dr. Vikram Mehta", "Pediatrics & Family Care"));
            doctorRepository.save(new Doctor("Dr. Kabir Sen", "Cardiology"));
            doctorRepository.save(new Doctor("Dr. Sneha Kulkarni", "Orthopedics"));
            doctorRepository.save(new Doctor("Dr. Arjun Nair", "ENT"));
        }

        if (patientRepository.count() > 0) {
            return;
        }

        Patient aarav = patientRepository.save(new Patient("Aarav Sharma", "Male", 34, "9876543210"));
        Patient priya = patientRepository.save(new Patient("Priya Nair", "Female", 28, "9876501234"));
        Patient rohan = patientRepository.save(new Patient("Rohan Verma", "Male", 46, "9822334455"));
        Patient meera = patientRepository.save(new Patient("Meera Iyer", "Female", 52, "9911223344"));

        LocalDate today = LocalDate.now();

        Appointment todayCompleted = new Appointment(
            aarav,
            "Dr. Ananya Rao (General Medicine)",
            LocalDateTime.of(today, LocalTime.of(9, 30))
        );
        todayCompleted.setStatus(AppointmentStatus.COMPLETED);
        todayCompleted = appointmentRepository.save(todayCompleted);

        Appointment todayScheduled1 = new Appointment(
            priya,
            "Dr. Vikram Mehta (Pediatrics & Family Care)",
            LocalDateTime.of(today, LocalTime.of(10, 30))
        );
        appointmentRepository.save(todayScheduled1);

        Appointment todayScheduled2 = new Appointment(
            rohan,
            "Dr. Kabir Sen (Cardiology)",
            LocalDateTime.of(today, LocalTime.of(11, 15))
        );
        appointmentRepository.save(todayScheduled2);

        Appointment pastCompleted = new Appointment(
            meera,
            "Dr. Ananya Rao (General Medicine)",
            LocalDateTime.of(today.minusDays(2), LocalTime.of(16, 0))
        );
        pastCompleted.setStatus(AppointmentStatus.COMPLETED);
        pastCompleted = appointmentRepository.save(pastCompleted);

        consultationRepository.save(new Consultation(
            todayCompleted,
            "120/80 mmHg",
            "98.6 °F",
            74,
            "Mild seasonal viral fever. Advised hydration, rest, and Paracetamol 500mg SOS."
        ));

        consultationRepository.save(new Consultation(
            pastCompleted,
            "138/88 mmHg",
            "98.4 °F",
            80,
            "Routine BP follow-up. Continue morning antihypertensive dose; low-salt diet advised."
        ));
    }
}
