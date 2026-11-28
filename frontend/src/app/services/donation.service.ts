import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from '../api';
import { Donation, HistoryEntry } from '../models';

@Injectable({ providedIn: 'root' })
export class DonationService {
  constructor(private http: HttpClient) {}

  create(donation: Donation): Observable<Donation> {
    return this.http.post<Donation>(`${API_URL}/donations`, donation);
  }

  update(id: number, donation: Donation): Observable<Donation> {
    return this.http.put<Donation>(`${API_URL}/donations/${id}`, donation);
  }

  // PB-07: send the image as a form upload with the field name "file"
  uploadImage(id: number, file: File): Observable<Donation> {
    const form = new FormData();
    form.append('file', file);
    return this.http.post<Donation>(`${API_URL}/donations/${id}/image`, form);
  }

  cancel(id: number): Observable<Donation> {
    return this.http.patch<Donation>(`${API_URL}/donations/${id}/cancel`, {});
  }

  getMyDonations(): Observable<Donation[]> {
    return this.http.get<Donation[]>(`${API_URL}/donations/mine`);
  }

  getById(id: number): Observable<Donation> {
    return this.http.get<Donation>(`${API_URL}/donations/${id}`);
  }

  // Empty filters are not sent
  // PB-19: the receiving charity confirms it got the food
  confirmReceipt(id: number): Observable<Donation> {
    return this.http.patch<Donation>(`${API_URL}/donations/${id}/receipt`, {});
  }

  // PB-20: status history
  getHistory(id: number): Observable<HistoryEntry[]> {
    return this.http.get<HistoryEntry[]>(`${API_URL}/donations/${id}/history`);
  }

  getAvailable(filters: { q?: string; category?: string; location?: string } = {}): Observable<Donation[]> {
    let params = new HttpParams();
    for (const [key, value] of Object.entries(filters)) {
      if (value && value.trim()) {
        params = params.set(key, value.trim());
      }
    }
    return this.http.get<Donation[]>(`${API_URL}/donations`, { params });
  }
}
