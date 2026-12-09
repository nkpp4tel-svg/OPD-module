import { DatePipe, NgFor, NgIf } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { ReportSummary } from '../../models/opd.models';
import { OpdApiService } from '../../services/opd-api.service';

@Component({
  selector: 'app-reports',
  standalone: true,
  imports: [NgIf, NgFor, DatePipe],
  templateUrl: './reports.component.html',
  styleUrl: './reports.component.css'
})
export class ReportsComponent implements OnInit {
  private readonly api = inject(OpdApiService);

  report: ReportSummary | null = null;
  loading = false;
  errorMessage = '';

  ngOnInit(): void {
    this.loadReport();
  }

  loadReport(): void {
    this.loading = true;
    this.errorMessage = '';
    this.api.getReportSummary().subscribe({
      next: (data) => {
        this.report = data;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.errorMessage = 'Failed to load OPD report summary.';
      }
    });
  }

  completionRate(completed: number, total: number): number {
    if (!total) return 0;
    return Math.round((completed / total) * 100);
  }

  printReport(): void {
    window.print();
  }

  exportConsultationsCsv(): void {
    if (!this.report || this.report.recentConsultations.length === 0) return;

    const headers = [
      'Consultation ID',
      'Patient Name',
      'Phone',
      'Doctor',
      'Blood Pressure',
      'Temperature',
      'Pulse Rate',
      'Notes',
      'Completed At'
    ];

    const escapeCsv = (val: string | number | null | undefined) => {
      const s = val === null || val === undefined ? '' : String(val);
      return `"${s.replace(/"/g, '""')}"`;
    };

    const rows = this.report.recentConsultations.map((c) => [
      c.id,
      c.patientName,
      c.patientPhone,
      c.doctorName,
      c.bloodPressure,
      c.temperature,
      c.pulseRate ?? '',
      c.notes,
      c.completedAt
    ].map(escapeCsv).join(','));

    const csv = [headers.join(','), ...rows].join('\r\n');
    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = 'opd-consultations-report.csv';
    link.click();
    URL.revokeObjectURL(url);
  }
}
