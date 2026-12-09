import { DatePipe, NgFor, NgIf } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import {
  ApiErrorResponse,
  Appointment,
  Consultation,
  Patient
} from '../../models/opd.models';
import { OpdApiService } from '../../services/opd-api.service';

@Component({
  selector: 'app-consultation',
  standalone: true,
  imports: [FormsModule, NgIf, NgFor, DatePipe],
  templateUrl: './consultation.component.html',
  styleUrl: './consultation.component.css'
})
export class ConsultationComponent implements OnInit {
  private readonly api = inject(OpdApiService);
  private readonly route = inject(ActivatedRoute);

  scheduledAppointments: Appointment[] = [];
  selectedAppointment: Appointment | null = null;
  existingConsultation: Consultation | null = null;

  patients: Patient[] = [];
  selectedHistoryPatientId: number | null = null;
  completedConsultations: Consultation[] = [];
  loadingHistory = false;

  selectedAppointmentId: number | null = null;
  bloodPressure = '';
  temperature = '';
  pulseRate: number | null = null;
  notes = '';

  submitting = false;
  successMessage = '';
  errorMessage = '';
  fieldErrors: Record<string, string> = {};

  ngOnInit(): void {
    const routeApptId = this.route.snapshot.paramMap.get('appointmentId');
    const queryPatientId = this.route.snapshot.queryParamMap.get('patientId');

    if (queryPatientId && !Number.isNaN(Number(queryPatientId))) {
      this.selectedHistoryPatientId = Number(queryPatientId);
    }

    this.loadPatients();
    this.loadScheduledAppointments(routeApptId ? Number(routeApptId) : null);
  }

  loadPatients(): void {
    this.api.getPatients().subscribe({
      next: (data) => {
        this.patients = data;
        if (this.selectedHistoryPatientId === null && data.length > 0) {
          this.selectedHistoryPatientId = data[0].id;
        }
        if (this.selectedHistoryPatientId !== null) {
          this.loadCompletedConsultations();
        }
      },
      error: () => {}
    });
  }

  loadScheduledAppointments(preselectApptId: number | null): void {
    this.api.getAllAppointments().subscribe({
      next: (all) => {
        this.scheduledAppointments = all.filter((a) => a.status === 'SCHEDULED');

        if (preselectApptId) {
          this.selectAppointmentById(preselectApptId);
        } else if (this.scheduledAppointments.length > 0) {
          this.selectAppointmentById(this.scheduledAppointments[0].id);
        }
      },
      error: () => {
        this.errorMessage = 'Failed to load appointments.';
      }
    });
  }

  onAppointmentSelectionChange(appointmentId: number | null): void {
    this.successMessage = '';
    this.errorMessage = '';
    this.fieldErrors = {};
    if (appointmentId) {
      this.selectAppointmentById(appointmentId);
    } else {
      this.selectedAppointment = null;
      this.existingConsultation = null;
    }
  }

  selectAppointmentById(appointmentId: number): void {
    this.selectedAppointmentId = appointmentId;
    this.existingConsultation = null;

    this.api.getAppointmentById(appointmentId).subscribe({
      next: (appt) => {
        this.selectedAppointment = appt;
        this.selectedHistoryPatientId = appt.patientId;
        this.loadCompletedConsultations();

        if (appt.status === 'COMPLETED') {
          this.api.getConsultationByAppointment(appt.id).subscribe({
            next: (consult) => {
              this.existingConsultation = consult;
            },
            error: () => {}
          });
        }
      },
      error: () => {
        this.errorMessage = 'Could not load selected appointment.';
      }
    });
  }

  loadCompletedConsultations(): void {
    if (!this.selectedHistoryPatientId) {
      this.completedConsultations = [];
      return;
    }

    this.loadingHistory = true;
    this.api.getCompletedConsultationsByPatient(Number(this.selectedHistoryPatientId)).subscribe({
      next: (data) => {
        this.completedConsultations = data;
        this.loadingHistory = false;
      },
      error: () => {
        this.loadingHistory = false;
      }
    });
  }

  completeConsultation(): void {
    this.successMessage = '';
    this.errorMessage = '';
    this.fieldErrors = {};

    if (!this.selectedAppointmentId) {
      this.fieldErrors['appointmentId'] = 'Select a scheduled appointment';
    }
    if (!this.bloodPressure.trim()) {
      this.fieldErrors['bloodPressure'] = 'Blood pressure is required (e.g. 120/80 mmHg)';
    }
    if (!this.temperature.trim()) {
      this.fieldErrors['temperature'] = 'Temperature is required (e.g. 98.6 °F)';
    }
    if (!this.notes.trim()) {
      this.fieldErrors['notes'] = 'Short consultation notes are required';
    }

    if (Object.keys(this.fieldErrors).length > 0 || !this.selectedAppointmentId) {
      return;
    }

    this.submitting = true;
    this.api.completeConsultation({
      appointmentId: Number(this.selectedAppointmentId),
      bloodPressure: this.bloodPressure.trim(),
      temperature: this.temperature.trim(),
      pulseRate: this.pulseRate !== null && this.pulseRate !== undefined ? Number(this.pulseRate) : null,
      notes: this.notes.trim()
    }).subscribe({
      next: (saved) => {
        this.submitting = false;
        this.successMessage = `Consultation completed for ${saved.patientName}.`;
        this.existingConsultation = saved;
        if (this.selectedAppointment) {
          this.selectedAppointment = { ...this.selectedAppointment, status: 'COMPLETED' };
        }
        this.bloodPressure = '';
        this.temperature = '';
        this.pulseRate = null;
        this.notes = '';

        this.selectedHistoryPatientId = saved.patientId;
        this.loadCompletedConsultations();
        this.api.getAllAppointments().subscribe({
          next: (all) => {
            this.scheduledAppointments = all.filter((a) => a.status === 'SCHEDULED');
          }
        });
      },
      error: (err) => {
        this.submitting = false;
        const apiErr = err?.error as ApiErrorResponse | undefined;
        if (apiErr?.fieldErrors) {
          this.fieldErrors = apiErr.fieldErrors;
        }
        this.errorMessage = apiErr?.message || 'Could not complete consultation.';
      }
    });
  }
}
