import { Component, inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AdminService } from '../../services/admin.service';
import { MonthlyReportRow } from '../../models';

// PB-26: monthly report and statistics
@Component({
  selector: 'app-admin-reports',
  imports: [FormsModule],
  templateUrl: './admin-reports.html'
})
export class AdminReports implements OnInit {
  private admin = inject(AdminService);

  years: number[] = [new Date().getFullYear(), new Date().getFullYear() - 1];
  year = new Date().getFullYear();
  rows: MonthlyReportRow[] = [];
  error = '';

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.admin.getMonthlyReport(this.year).subscribe({
      next: rows => this.rows = rows,
      error: () => this.error = 'Could not load the report'
    });
  }

  total(field: 'created' | 'completed' | 'cancelled' | 'expired' | 'portionsDelivered'): number {
    return this.rows.reduce((sum, r) => sum + r[field], 0);
  }

  // Share of created donations that reached the charity
  get completionRate(): string {
    const created = this.total('created');
    return created ? Math.round((this.total('completed') / created) * 100) + '%' : '-';
  }

  print(): void {
    window.print();
  }
}
