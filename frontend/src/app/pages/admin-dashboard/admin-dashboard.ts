import { Component, inject, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AdminService } from '../../services/admin.service';
import { Dashboard } from '../../models';

// PB-25: key numbers for the administrator (admin home page)
@Component({
  selector: 'app-admin-dashboard',
  imports: [RouterLink],
  templateUrl: './admin-dashboard.html'
})
export class AdminDashboard implements OnInit {
  private admin = inject(AdminService);

  data: Dashboard | null = null;
  error = '';
  statuses = ['AVAILABLE', 'REQUESTED', 'APPROVED', 'ASSIGNED', 'PICKED_UP', 'DELIVERED', 'COMPLETED', 'CANCELLED', 'EXPIRED'];
  roles = ['DONOR', 'CHARITY', 'VOLUNTEER', 'ADMIN'];

  ngOnInit(): void {
    this.admin.getDashboard().subscribe({
      next: d => this.data = d,
      error: () => this.error = 'Could not load the dashboard'
    });
  }

  // Width of the bar in the "Donations by status" chart
  barWidth(count: number): number {
    const max = Math.max(1, ...Object.values(this.data?.donationsByStatus ?? {}));
    return Math.round((count / max) * 100);
  }
}
