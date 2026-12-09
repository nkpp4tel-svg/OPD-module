import { DatePipe, NgFor, NgIf } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiErrorResponse, Patient, PatientRequest } from '../../models/opd.models';
import { OpdApiService } from '../../services/opd-api.service';

@Component({
  selector: 'app-patients',
  standalone: true,
  imports: [FormsModule, NgIf, NgFor, DatePipe],
  templateUrl: './patients.component.html',
  styleUrl: './patients.component.css'
})
export class PatientsComponent implements OnInit {
  private readonly api = inject(OpdApiService);
  private readonly router = inject(Router);

  patients: Patient[] = [];
  searchQuery = '';
  loadingList = false;
  submitting = false;

  successMessage = '';
  errorMessage = '';
  fieldErrors: Record<string, string> = {};

  form: PatientRequest = {
    name: '',
    gender: 'Male',
    age: null,
    phoneNumber: ''
  };

  ngOnInit(): void {
    this.loadPatients();
  }

  loadPatients(): void {
    this.loadingList = true;
    this.api.getPatients(this.searchQuery).subscribe({
      next: (data) => {
        this.patients = data;
        this.loadingList = false;
      },
      error: () => {
        this.loadingList = false;
        this.errorMessage = 'Failed to load patients. Check if the backend server is running.';
      }
    });
  }

  onSearchChange(): void {
    this.loadPatients();
  }

  clearSearch(): void {
    this.searchQuery = '';
    this.loadPatients();
  }

  registerPatient(): void {
    this.successMessage = '';
    this.errorMessage = '';
    this.fieldErrors = {};

    if (!this.form.name.trim()) {
      this.fieldErrors['name'] = 'Patient name is required';
    }
    if (!this.form.gender) {
      this.fieldErrors['gender'] = 'Gender is required';
    }
    if (this.form.age === null || this.form.age < 0 || this.form.age > 150) {
      this.fieldErrors['age'] = 'Enter a valid age (0-150)';
    }
    if (!this.form.phoneNumber.trim() || !/^[0-9+\-\s]{7,20}$/.test(this.form.phoneNumber.trim())) {
      this.fieldErrors['phoneNumber'] = 'Enter a valid 7-20 digit phone number';
    }

    if (Object.keys(this.fieldErrors).length > 0) {
      return;
    }

    this.submitting = true;
    this.api.registerPatient({
      name: this.form.name.trim(),
      gender: this.form.gender,
      age: Number(this.form.age),
      phoneNumber: this.form.phoneNumber.trim()
    }).subscribe({
      next: (created) => {
        this.submitting = false;
        this.successMessage = `Registered patient "${created.name}" (ID #${created.id}).`;
        this.form = { name: '', gender: 'Male', age: null, phoneNumber: '' };
        this.loadPatients();
      },
      error: (err) => {
        this.submitting = false;
        const apiErr = err?.error as ApiErrorResponse | undefined;
        if (apiErr?.fieldErrors) {
          this.fieldErrors = apiErr.fieldErrors;
        }
        this.errorMessage = apiErr?.message || 'Could not register patient.';
      }
    });
  }

  bookForPatient(patient: Patient): void {
    this.router.navigate(['/appointments'], { queryParams: { patientId: patient.id } });
  }

  viewConsultations(patient: Patient): void {
    this.router.navigate(['/consultation'], { queryParams: { patientId: patient.id } });
  }
}
