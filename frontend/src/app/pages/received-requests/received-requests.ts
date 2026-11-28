import { Component, inject, OnInit } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { RequestService } from '../../services/request.service';
import { DonationRequest } from '../../models';

// PB-12: the donor sees requests for their donations and approves or rejects them (UC-03)
@Component({
  selector: 'app-received-requests',
  imports: [DatePipe, RouterLink],
  templateUrl: './received-requests.html'
})
export class ReceivedRequests implements OnInit {
  private requestService = inject(RequestService);

  requests: DonationRequest[] = [];
  loaded = false;
  busyId: number | null = null;
  error = '';
  message = '';

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.requestService.getReceivedRequests().subscribe({
      next: list => { this.requests = list; this.loaded = true; },
      error: () => this.error = 'Could not load requests'
    });
  }

  get pendingCount(): number {
    return this.requests.filter(r => r.status === 'PENDING').length;
  }

  decide(r: DonationRequest, decision: 'APPROVED' | 'REJECTED'): void {
    this.error = '';
    this.message = '';
    this.busyId = r.requestId;
    this.requestService.decide(r.requestId, decision).subscribe({
      next: () => {
        this.busyId = null;
        this.message = decision === 'APPROVED'
          ? `You approved ${r.charityName}'s request for "${r.foodType}".`
          : `You rejected the request. "${r.foodType}" is available again for other charities.`;
        this.load();
      },
      error: err => {
        this.busyId = null;
        this.error = err.error?.message ?? 'Could not save your decision';
      }
    });
  }
}
