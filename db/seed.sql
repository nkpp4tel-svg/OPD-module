-- Demo Seed Data for OPD Mini-Module (safe for initial MySQL startup)
USE opd_db;

INSERT INTO doctors (id, name, specialization) VALUES
    (1, 'Dr. Ananya Rao', 'General Medicine'),
    (2, 'Dr. Vikram Mehta', 'Pediatrics & Family Care'),
    (3, 'Dr. Kabir Sen', 'Cardiology'),
    (4, 'Dr. Sneha Kulkarni', 'Orthopedics'),
    (5, 'Dr. Arjun Nair', 'ENT')
ON DUPLICATE KEY UPDATE specialization = VALUES(specialization);

INSERT INTO patients (id, name, gender, age, phone_number) VALUES
    (1, 'Aarav Sharma', 'Male', 34, '9876543210'),
    (2, 'Priya Nair', 'Female', 28, '9876501234'),
    (3, 'Rohan Verma', 'Male', 46, '9822334455'),
    (4, 'Meera Iyer', 'Female', 52, '9911223344')
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO appointments (id, patient_id, doctor_name, appointment_date_time, status) VALUES
    (1, 1, 'Dr. Ananya Rao (General Medicine)', CONCAT(CURDATE(), ' 09:30:00'), 'COMPLETED'),
    (2, 2, 'Dr. Vikram Mehta (Pediatrics & Family Care)', CONCAT(CURDATE(), ' 10:30:00'), 'SCHEDULED'),
    (3, 3, 'Dr. Kabir Sen (Cardiology)', CONCAT(CURDATE(), ' 11:15:00'), 'SCHEDULED'),
    (4, 4, 'Dr. Ananya Rao (General Medicine)', CONCAT(DATE_SUB(CURDATE(), INTERVAL 2 DAY), ' 16:00:00'), 'COMPLETED')
ON DUPLICATE KEY UPDATE status = VALUES(status);

INSERT INTO consultations (id, appointment_id, blood_pressure, temperature, pulse_rate, notes, completed_at) VALUES
    (1, 1, '120/80 mmHg', '98.6 °F', 74, 'Mild seasonal viral fever. Advised hydration, rest, and Paracetamol 500mg SOS.', CONCAT(CURDATE(), ' 09:50:00')),
    (2, 4, '138/88 mmHg', '98.4 °F', 80, 'Routine BP follow-up. Continue morning antihypertensive dose; low-salt diet advised.', CONCAT(DATE_SUB(CURDATE(), INTERVAL 2 DAY), ' 16:20:00'))
ON DUPLICATE KEY UPDATE notes = VALUES(notes);
