import { DatePipe, NgClass, NgFor, NgIf } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { ApiErrorResponse, Appointment, Patient } from '../../models/opd.models';
import { OpdApiService } from '../../services/opd-api.service';

@Component({
  selector: 'app-appointments',
  standalone: true,
  imports: [FormsModule, NgIf, NgFor, NgClass, DatePipe],
  templateUrl: './appointments.component.html',
  styleUrl: './appointments.component.css'
})
export class AppointmentsComponent implements OnInit {
  private readonly api = inject(OpdApiService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  patients: Patient[] = [];
  doctors: string[] = [];
  showAddDoctor = false;
  newDoctorName = '';
  newDoctorSpecialization = '';
  addingDoctor = false;
  doctorError = '';

  appointments: Appointment[] = [];
  viewMode: 'today' | 'all' = 'today';
  loadingList = false;
  submitting = false;

  patientId: number | null = null;
  doctorName = '';
  appointmentDateTime = this.defaultDateTimeValue();

  successMessage = '';
  errorMessage = '';
  fieldErrors: Record<string, string> = {};

  ngOnInit(): void {
    const queryPatientId = this.route.snapshot.queryParamMap.get('patientId');
    if (queryPatientId && !Number.isNaN(Number(queryPatientId))) {
      this.patientId = Number(queryPatientId);
    }

    this.loadDoctors();
    this.loadPatients();
    this.loadAppointments();
  }

  loadDoctors(): void {
    this.api.getDoctors().subscribe({
      next: (docs) => {
        this.doctors = docs;
        if (docs.length > 0 && (!this.doctorName || !docs.includes(this.doctorName))) {
          this.doctorName = docs[0];
        }
      },
      error: () => {}
    });
  }

  toggleAddDoctor(): void {
    this.showAddDoctor = !this.showAddDoctor;
    this.doctorError = '';
  }

  saveNewDoctor(): void {
    this.doctorError = '';
    this.successMessage = '';
    if (!this.newDoctorName.trim()) {
      this.doctorError = 'Doctor name is required.';
      return;
    }

    this.addingDoctor = true;
    this.api.addDoctor({
      name: this.newDoctorName.trim(),
      specialization: this.newDoctorSpecialization.trim()
    }).subscribe({
      next: (created) => {
        this.addingDoctor = false;
        this.newDoctorName = '';
        this.newDoctorSpecialization = '';
        this.showAddDoctor = false;
        this.doctorName = created.displayName;
        this.successMessage = `Added doctor "${created.displayName}".`;
        this.loadDoctors();
      },
      error: (err) => {
        this.addingDoctor = false;
        const apiErr = err?.error as ApiErrorResponse | undefined;
        this.doctorError = apiErr?.fieldErrors?.['name'] || apiErr?.message || 'Could not add doctor.';
      }
    });
  }

  loadPatients(): void {
    this.api.getPatients().subscribe({
      next: (data) => {
        this.patients = data;
        if (this.patientId === null && data.length > 0) {
          this.patientId = data[0].id;
        }
      },
      error: () => {
        this.errorMessage = 'Failed to load patients list.';
      }
    });
  }

  setViewMode(mode: 'today' | 'all'): void {
    this.viewMode = mode;
    this.loadAppointments();
  }

  loadAppointments(): void {
    this.loadingList = true;
    const obs = this.viewMode === 'today'
      ? this.api.getTodayAppointments()
      : this.api.getAllAppointments();

    obs.subscribe({
      next: (data) => {
        this.appointments = data;
        this.loadingList = false;
      },
      error: () => {
        this.loadingList = false;
        this.errorMessage = 'Failed to load appointments.';
      }
    });
  }

  bookAppointment(): void {
    this.successMessage = '';
    this.errorMessage = '';
    this.fieldErrors = {};

    if (!this.patientId) {
      this.fieldErrors['patientId'] = 'Please select a patient';
    }
    if (!this.doctorName.trim()) {
      this.fieldErrors['doctorName'] = 'Please select a doctor';
    }
    if (!this.appointmentDateTime) {
      this.fieldErrors['appointmentDateTime'] = 'Date and time are required';
    }

    if (Object.keys(this.fieldErrors).length > 0 || !this.patientId) {
      return;
    }

    this.submitting = true;
    this.api.bookAppointment({
      patientId: Number(this.patientId),
      doctorName: this.doctorName,
      appointmentDateTime: this.appointmentDateTime
    }).subscribe({
      next: (created) => {
        this.submitting = false;
        this.successMessage = `Booked appointment #${created.id} for ${created.patientName} with ${created.doctorName}.`;
        this.loadAppointments();
      },
      error: (err) => {
        this.submitting = false;
        const apiErr = err?.error as ApiErrorResponse | undefined;
        if (apiErr?.fieldErrors) {
          this.fieldErrors = apiErr.fieldErrors;
        }
        this.errorMessage = apiErr?.message || 'Could not book appointment.';
      }
    });
  }

  openConsultation(appointment: Appointment): void {
    this.router.navigate(['/consultation', appointment.id]);
  }

  cancelAppointment(appointment: Appointment): void {
    this.errorMessage = '';
    this.successMessage = '';
    this.api.cancelAppointment(appointment.id).subscribe({
      next: () => {
        this.successMessage = `Appointment #${appointment.id} cancelled.`;
        this.loadAppointments();
      },
      error: (err) => {
        this.errorMessage = err?.error?.message || 'Unable to cancel appointment.';
      }
    });
  }

  statusBadgeClass(status: string): string {
    if (status === 'COMPLETED') return 'badge-completed';
    if (status === 'CANCELLED') return 'badge-cancelled';
    return 'badge-scheduled';
  }

  private defaultDateTimeValue(): string {
    const now = new Date();
    const pad = (n: number) => String(n).padStart(2, '0');
    const mins = Math.ceil(now.getMinutes() / 15) * 15;
    if (mins === 60) {
      now.setHours(now.getHours() + 1, 0, 0, 0);
    } else {
      now.setMinutes(mins, 0, 0);
    }
    return `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())}T${pad(now.getHours())}:${pad(now.getMinutes())}`;
  }
}
