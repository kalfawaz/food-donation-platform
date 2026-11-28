import { Component, inject, OnInit } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { DonationService } from '../../services/donation.service';
import { Donation, FOOD_CATEGORIES, isNearExpiry } from '../../models';

// PB-09 browse + PB-10 search and filter
@Component({
  selector: 'app-available-donations',
  imports: [DatePipe, FormsModule, RouterLink],
  templateUrl: './available-donations.html'
})
export class AvailableDonations implements OnInit {
  isNearExpiry = isNearExpiry;
  private donationService = inject(DonationService);

  categories = FOOD_CATEGORIES;
  filters = { q: '', category: '', location: '' };
  donations: Donation[] = [];
  loaded = false;
  error = '';

  ngOnInit(): void {
    this.search();
  }

  search(): void {
    this.error = '';
    this.donationService.getAvailable(this.filters).subscribe({
      next: list => { this.donations = list; this.loaded = true; },
      error: () => this.error = 'Could not load donations'
    });
  }

  clear(): void {
    this.filters = { q: '', category: '', location: '' };
    this.search();
  }

  get hasFilters(): boolean {
    return !!(this.filters.q || this.filters.category || this.filters.location);
  }
}
