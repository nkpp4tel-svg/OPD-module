import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  Appointment,
  AppointmentRequest,
  Consultation,
  ConsultationRequest,
  Doctor,
  DoctorRequest,
  Patient,
  PatientRequest,
  ReportSummary
} from '../models/opd.models';

@Injectable({ providedIn: 'root' })
export class OpdApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = environment.apiBaseUrl;

  // --- Patients ---
  getPatients(search?: string): Observable<Patient[]> {
    let params = new HttpParams();
    if (search && search.trim()) {
      params = params.set('search', search.trim());
    }
    return this.http.get<Patient[]>(`${this.baseUrl}/patients`, { params });
  }

  getPatientById(id: number): Observable<Patient> {
    return this.http.get<Patient>(`${this.baseUrl}/patients/${id}`);
  }

  registerPatient(payload: PatientRequest): Observable<Patient> {
    return this.http.post<Patient>(`${this.baseUrl}/patients`, payload);
  }

  // --- Appointments ---
  getTodayAppointments(): Observable<Appointment[]> {
    return this.http.get<Appointment[]>(`${this.baseUrl}/appointments/today`);
  }

  getAllAppointments(): Observable<Appointment[]> {
    return this.http.get<Appointment[]>(`${this.baseUrl}/appointments`);
  }

  getAppointmentById(id: number): Observable<Appointment> {
    return this.http.get<Appointment>(`${this.baseUrl}/appointments/${id}`);
  }

  bookAppointment(payload: AppointmentRequest): Observable<Appointment> {
    return this.http.post<Appointment>(`${this.baseUrl}/appointments`, payload);
  }

  cancelAppointment(id: number): Observable<Appointment> {
    return this.http.patch<Appointment>(`${this.baseUrl}/appointments/${id}/cancel`, {});
  }

  getDoctors(): Observable<string[]> {
    return this.http.get<string[]>(`${this.baseUrl}/appointments/doctors`);
  }

  getDoctorList(): Observable<Doctor[]> {
    return this.http.get<Doctor[]>(`${this.baseUrl}/doctors`);
  }

  addDoctor(payload: DoctorRequest): Observable<Doctor> {
    return this.http.post<Doctor>(`${this.baseUrl}/doctors`, payload);
  }

  // --- Consultations ---
  completeConsultation(payload: ConsultationRequest): Observable<Consultation> {
    return this.http.post<Consultation>(`${this.baseUrl}/consultations`, payload);
  }

  getCompletedConsultationsByPatient(patientId: number): Observable<Consultation[]> {
    return this.http.get<Consultation[]>(`${this.baseUrl}/consultations/patient/${patientId}`);
  }

  getConsultationByAppointment(appointmentId: number): Observable<Consultation> {
    return this.http.get<Consultation>(`${this.baseUrl}/consultations/appointment/${appointmentId}`);
  }

  // --- Sample Reports ---
  getReportSummary(): Observable<ReportSummary> {
    return this.http.get<ReportSummary>(`${this.baseUrl}/reports/summary`);
  }
}
