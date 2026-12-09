import { Routes } from '@angular/router';
import { authGuard } from './guards/auth.guard';
import { AppointmentsComponent } from './pages/appointments/appointments.component';
import { ConsultationComponent } from './pages/consultation/consultation.component';
import { LoginComponent } from './pages/login/login.component';
import { PatientsComponent } from './pages/patients/patients.component';
import { ReportsComponent } from './pages/reports/reports.component';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'patients', component: PatientsComponent, canActivate: [authGuard] },
  { path: 'appointments', component: AppointmentsComponent, canActivate: [authGuard] },
  { path: 'consultation', component: ConsultationComponent, canActivate: [authGuard] },
  { path: 'consultation/:appointmentId', component: ConsultationComponent, canActivate: [authGuard] },
  { path: 'reports', component: ReportsComponent, canActivate: [authGuard] },
  { path: '', redirectTo: 'patients', pathMatch: 'full' },
  { path: '**', redirectTo: 'patients' }
];
