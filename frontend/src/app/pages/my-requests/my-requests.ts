import { Component, inject, OnInit } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { RequestService } from '../../services/request.service';
import { DonationService } from '../../services/donation.service';
import { DonationRequest } from '../../models';

// PB-21: the charity sees the status of its requests (Pending, Approved, Rejected)
@Component({
  selector: 'app-my-requests',
  imports: [DatePipe, RouterLink],
  templateUrl: './my-requests.html'
})
export class MyRequests implements OnInit {
  private requestService = inject(RequestService);
  private donationService = inject(DonationService);

  requests: DonationRequest[] = [];
  loaded = false;
  error = '';
  message = '';

  ngOnInit(): void {
    this.load();
  }

  // PB-19: confirm the food arrived -> donation COMPLETED
  confirmReceipt(r: DonationRequest): void {
    this.error = '';
    this.donationService.confirmReceipt(r.donationId).subscribe({
      next: () => { this.message = `Thank you! "${r.foodType}" is marked as received.`; this.load(); },
      error: err => this.error = err.error?.message ?? 'Could not confirm receipt'
    });
  }

  load(): void {
    this.requestService.getMyRequests().subscribe({
      next: list => { this.requests = list; this.loaded = true; },
      error: () => this.error = 'Could not load your requests'
    });
  }
}
