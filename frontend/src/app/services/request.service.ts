import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from '../api';
import { DonationRequest } from '../models';

@Injectable({ providedIn: 'root' })
export class RequestService {
  constructor(private http: HttpClient) {}

  // PB-11: the charity requests a donation
  requestDonation(donationId: number, note: string): Observable<DonationRequest> {
    return this.http.post<DonationRequest>(`${API_URL}/donations/${donationId}/requests`, { note });
  }

  // PB-21: the charity's own requests
  getMyRequests(): Observable<DonationRequest[]> {
    return this.http.get<DonationRequest[]>(`${API_URL}/requests/mine`);
  }

  // PB-12: requests for the donor's donations
  getReceivedRequests(): Observable<DonationRequest[]> {
    return this.http.get<DonationRequest[]>(`${API_URL}/requests/received`);
  }

  // PB-12: approve or reject
  decide(requestId: number, decision: 'APPROVED' | 'REJECTED'): Observable<DonationRequest> {
    return this.http.patch<DonationRequest>(`${API_URL}/requests/${requestId}`, { decision });
  }
}
