import { Component, inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { DonationService } from '../../services/donation.service';
import { Donation, FOOD_CATEGORIES } from '../../models';
import { API_URL } from '../../api';
import { switchMap, of } from 'rxjs';

// PB-05/PB-06 create a donation, and PB-08 edit one (same form, route /donations/:id/edit)
@Component({
  selector: 'app-new-donation',
  imports: [FormsModule],
  templateUrl: './new-donation.html'
})
export class NewDonation implements OnInit {
  private donations = inject(DonationService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);

  categories = FOOD_CATEGORIES;
  editId: number | null = null;

  donation: Donation = {
    foodType: '', category: '', quantity: null,
    preparedAt: '', expiresAt: '', pickupLocation: '', description: ''
  };
  error = '';
  loading = false;

  // PB-07: optional image
  imageFile: File | null = null;
  imagePreview: string | null = null;
  readonly maxImageBytes = 2 * 1024 * 1024;

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.editId = Number(id);
      this.donations.getById(this.editId).subscribe({
        next: d => this.donation = {
          ...d,
          imageUrl: d.imageUrl,
          // the date input needs "yyyy-MM-ddTHH:mm"
          preparedAt: d.preparedAt.slice(0, 16),
          expiresAt: d.expiresAt.slice(0, 16)
        },
        error: err => this.error = err.error?.message ?? 'Could not load this donation'
      });
    }
  }

  onImageSelected(event: Event): void {
    this.error = '';
    const file = (event.target as HTMLInputElement).files?.[0] ?? null;
    if (!file) {
      return;
    }
    if (!['image/jpeg', 'image/png'].includes(file.type)) {
      this.error = 'Only JPG and PNG images are allowed';
      return;
    }
    if (file.size > this.maxImageBytes) {
      this.error = 'The image must be 2 MB or smaller';
      return;
    }
    this.imageFile = file;
    this.imagePreview = URL.createObjectURL(file);
  }

  removeImage(): void {
    this.imageFile = null;
    this.imagePreview = null;
  }

  // Shows the new image if one was chosen, otherwise the saved one
  get shownImage(): string | null {
    if (this.imagePreview) {
      return this.imagePreview;
    }
    return this.donation.imageUrl ? API_URL.replace('/api', '') + this.donation.imageUrl : null;
  }

  submit(): void {
    this.error = '';
    // Quick check in the browser; the server checks again (Section 4.3 acceptance criteria)
    if (new Date(this.donation.expiresAt) <= new Date(this.donation.preparedAt)) {
      this.error = 'Expiry time must be after preparation time';
      return;
    }
    this.loading = true;
    const request = this.editId
      ? this.donations.update(this.editId, this.donation)
      : this.donations.create(this.donation);
    request.pipe(
      // after the donation is saved, upload the image (if one was chosen)
      switchMap(saved => this.imageFile ? this.donations.uploadImage(saved.donationId!, this.imageFile) : of(saved))
    ).subscribe({
      next: () => this.router.navigate(['/donations/mine']),
      error: err => {
        this.loading = false;
        this.error = err.error?.message ?? 'Could not save the donation';
      }
    });
  }
}
