import { Component, inject, OnInit } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { DonationService } from '../../services/donation.service';
import { Donation, isNearExpiry } from '../../models';

@Component({
  selector: 'app-my-donations',
  imports: [DatePipe, RouterLink],
  templateUrl: './my-donations.html'
})
export class MyDonations implements OnInit {
  isNearExpiry = isNearExpiry;
  private donationService = inject(DonationService);

  donations: Donation[] = [];
  confirmCancelId: number | null = null;   // the row asking "Cancel this donation?"
  error = '';
  message = '';

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.donationService.getMyDonations().subscribe({
      next: list => this.donations = list,
      error: () => this.error = 'Could not load your donations'
    });
  }

  // PB-08: cancel an available donation
  cancel(d: Donation): void {
    this.error = '';
    this.donationService.cancel(d.donationId!).subscribe({
      next: () => {
        this.confirmCancelId = null;
        this.message = `"${d.foodType}" was cancelled`;
        this.load();
      },
      error: err => this.error = err.error?.message ?? 'Could not cancel the donation'
    });
  }
}
