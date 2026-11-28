import { Component, inject, OnInit } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { AdminService } from '../../services/admin.service';
import { Donation, UserSummary } from '../../models';

// PB-15: the administrator assigns volunteers and follows deliveries
@Component({
  selector: 'app-admin-deliveries',
  imports: [DatePipe, FormsModule, RouterLink],
  templateUrl: './admin-deliveries.html'
})
export class AdminDeliveries implements OnInit {
  private admin = inject(AdminService);

  waiting: Donation[] = [];        // APPROVED, need a volunteer
  inProgress: Donation[] = [];     // ASSIGNED, PICKED_UP, DELIVERED
  volunteers: UserSummary[] = [];
  chosen: Record<number, number | null> = {};   // donationId -> volunteerId
  loaded = false;
  error = '';
  message = '';

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    forkJoin({
      waiting: this.admin.getDonations(['APPROVED']),
      inProgress: this.admin.getDonations(['ASSIGNED', 'PICKED_UP', 'DELIVERED']),
      volunteers: this.admin.getUsers('VOLUNTEER'),
    }).subscribe({
      next: r => {
        this.waiting = r.waiting;
        this.inProgress = r.inProgress;
        this.volunteers = r.volunteers.filter(v => !v.disabled);
        this.loaded = true;
      },
      error: () => this.error = 'Could not load deliveries'
    });
  }

  assign(d: Donation): void {
    const volunteerId = this.chosen[d.donationId!];
    if (!volunteerId) {
      this.error = 'Please choose a volunteer first';
      return;
    }
    this.error = '';
    this.admin.assignVolunteer(d.donationId!, volunteerId).subscribe({
      next: a => { this.message = `${a.volunteerName} will deliver "${d.foodType}" to ${d.charityName}.`; this.load(); },
      error: err => this.error = err.error?.message ?? 'Could not assign the volunteer'
    });
  }
}
