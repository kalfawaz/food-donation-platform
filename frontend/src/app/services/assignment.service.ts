import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from '../api';
import { Assignment } from '../models';

// Volunteer deliveries (PB-16, PB-17, PB-18)
@Injectable({ providedIn: 'root' })
export class AssignmentService {
  constructor(private http: HttpClient) {}

  getMyAssignments(): Observable<Assignment[]> {
    return this.http.get<Assignment[]>(`${API_URL}/assignments/mine`);
  }

  confirmPickup(id: number): Observable<Assignment> {
    return this.http.patch<Assignment>(`${API_URL}/assignments/${id}/pickup`, {});
  }

  confirmDelivery(id: number): Observable<Assignment> {
    return this.http.patch<Assignment>(`${API_URL}/assignments/${id}/deliver`, {});
  }
}
