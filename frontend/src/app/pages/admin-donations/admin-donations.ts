import { Component, inject, OnInit } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AdminService } from '../../services/admin.service';
import { Donation } from '../../models';

// PB-24 monitor all donations, PB-23 remove problematic listings
@Component({
  selector: 'app-admin-donations',
  imports: [DatePipe, FormsModule, RouterLink],
  templateUrl: './admin-donations.html'
})
export class AdminDonations implements OnInit {
  private admin = inject(AdminService);

  statuses = ['AVAILABLE', 'REQUESTED', 'APPROVED', 'ASSIGNED', 'PICKED_UP', 'DELIVERED', 'COMPLETED', 'CANCELLED', 'EXPIRED'];
  statusFilter = '';
  search = '';
  donations: Donation[] = [];
  loaded = false;
  removingId: number | null = null;   // row showing the "reason" box
  reason = '';
  error = '';
  message = '';

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    // EXPIRED is not saved in the database (it is AVAILABLE + past expiry), so it is filtered here
    const serverFilter = this.statusFilter && this.statusFilter !== 'EXPIRED' ? [this.statusFilter] : [];
    this.admin.getDonations(serverFilter).subscribe({
      next: list => {
        this.donations = this.statusFilter === 'EXPIRED' ? list.filter(d => d.status === 'EXPIRED') : list;
        this.loaded = true;
      },
      error: () => this.error = 'Could not load donations'
    });
  }

  get shown(): Donation[] {
    const q = this.search.trim().toLowerCase();
    return q ? this.donations.filter(d =>
      (d.foodType + ' ' + d.donorName + ' ' + d.pickupLocation).toLowerCase().includes(q)) : this.donations;
  }

  canRemove(d: Donation): boolean {
    return d.status === 'AVAILABLE' || d.status === 'REQUESTED' || d.status === 'EXPIRED';
  }

  startRemove(d: Donation): void {
    this.removingId = d.donationId!;
    this.reason = '';
    this.error = '';
  }

  confirmRemove(d: Donation): void {
    this.admin.removeListing(d.donationId!, this.reason).subscribe({
      next: () => {
        this.message = `"${d.foodType}" was removed.`;
        this.removingId = null;
        this.load();
      },
      error: err => this.error = err.error?.message ?? 'Could not remove the listing'
    });
  }
}
