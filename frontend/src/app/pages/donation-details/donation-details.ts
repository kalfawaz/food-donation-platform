import { Component, inject, OnInit } from '@angular/core';
import { DatePipe, Location } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { DonationService } from '../../services/donation.service';
import { Donation, HistoryEntry, isNearExpiry } from '../../models';
import { API_URL } from '../../api';
import { AuthService } from '../../services/auth.service';
import { RequestService } from '../../services/request.service';

// PB-13: full details of one donation
@Component({
  selector: 'app-donation-details',
  imports: [DatePipe, FormsModule, RouterLink],
  templateUrl: './donation-details.html'
})
export class DonationDetails implements OnInit {
  isNearExpiry = isNearExpiry;
  private route = inject(ActivatedRoute);
  private donationService = inject(DonationService);
  private location = inject(Location);
  private requestService = inject(RequestService);
  protected auth = inject(AuthService);

  donation: Donation | null = null;
  history: HistoryEntry[] = [];
  error = '';
  receiptMessage = '';

  // PB-11: request form (charities only)
  note = '';
  requesting = false;
  requestError = '';
  requestSent = false;

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.load(id);
  }

  load(id: number): void {
    this.donationService.getById(id).subscribe({
      next: d => this.donation = d,
      error: err => this.error = err.error?.message ?? 'Could not load this donation'
    });
    // PB-20: history is only shown to people involved in the donation (the server decides)
    this.donationService.getHistory(id).subscribe({
      next: h => this.history = h,
      error: () => this.history = []
    });
  }

  // PB-19: the receiving charity confirms it got the food
  get canConfirmReceipt(): boolean {
    return this.auth.hasRole('CHARITY') && this.donation?.status === 'DELIVERED';
  }

  confirmReceipt(): void {
    this.donationService.confirmReceipt(this.donation!.donationId!).subscribe({
      next: () => { this.receiptMessage = 'Thank you! The donation is now completed.'; this.load(this.donation!.donationId!); },
      error: err => this.error = err.error?.message ?? 'Could not confirm receipt'
    });
  }

  get canRequest(): boolean {
    return this.auth.hasRole('CHARITY') && this.donation?.status === 'AVAILABLE' && !this.requestSent;
  }

  sendRequest(): void {
    if (!this.donation) {
      return;
    }
    this.requesting = true;
    this.requestError = '';
    this.requestService.requestDonation(this.donation.donationId!, this.note).subscribe({
      next: () => {
        this.requesting = false;
        this.requestSent = true;
        this.donation = { ...this.donation!, status: 'REQUESTED' };
      },
      error: err => {
        this.requesting = false;
        this.requestError = err.error?.message ?? 'Could not send the request';
      }
    });
  }

  // imageUrl from the API looks like /api/images/file.jpg
  imageSrc(url: string): string {
    return API_URL.replace('/api', '') + url;
  }

  back(): void {
    this.location.back();
  }
}
