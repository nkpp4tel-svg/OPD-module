export interface Patient {
  id: number;
  name: string;
  gender: string;
  age: number;
  phoneNumber: string;
  createdAt: string;
}

export interface PatientRequest {
  name: string;
  gender: string;
  age: number | null;
  phoneNumber: string;
}

export type AppointmentStatus = 'SCHEDULED' | 'COMPLETED' | 'CANCELLED';

export interface Appointment {
  id: number;
  patientId: number;
  patientName: string;
  patientGender: string;
  patientAge: number;
  patientPhone: string;
  doctorName: string;
  appointmentDateTime: string;
  status: AppointmentStatus;
  createdAt: string;
}

export interface AppointmentRequest {
  patientId: number;
  doctorName: string;
  appointmentDateTime: string;
}

export interface Consultation {
  id: number;
  appointmentId: number;
  patientId: number;
  patientName: string;
  patientGender: string;
  patientAge: number;
  patientPhone: string;
  doctorName: string;
  appointmentDateTime: string;
  bloodPressure: string;
  temperature: string;
  pulseRate: number | null;
  notes: string;
  completedAt: string;
}

export interface ConsultationRequest {
  appointmentId: number;
  bloodPressure: string;
  temperature: string;
  pulseRate: number | null;
  notes: string;
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  username: string;
  displayName: string;
  role: string;
}

export interface DoctorSummary {
  doctorName: string;
  totalAppointments: number;
  completedAppointments: number;
  scheduledAppointments: number;
}

export interface ReportSummary {
  totalPatients: number;
  todayAppointments: number;
  todayScheduled: number;
  todayCompleted: number;
  totalCompletedConsultations: number;
  doctorSummaries: DoctorSummary[];
  recentConsultations: Consultation[];
}

export interface Doctor {
  id: number;
  name: string;
  specialization: string | null;
  displayName: string;
  createdAt: string;
}

export interface DoctorRequest {
  name: string;
  specialization: string;
}

export interface ApiErrorResponse {
  status?: number;
  error?: string;
  message?: string;
  fieldErrors?: Record<string, string>;
}
