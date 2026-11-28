import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from '../api';
import { Assignment, Dashboard, Donation, MonthlyReportRow, Role, UserSummary } from '../models';

// Administrator calls (PB-15, PB-22)
@Injectable({ providedIn: 'root' })
export class AdminService {
  constructor(private http: HttpClient) {}

  getUsers(role?: Role | ''): Observable<UserSummary[]> {
    const params = role ? new HttpParams().set('role', role) : new HttpParams();
    return this.http.get<UserSummary[]>(`${API_URL}/admin/users`, { params });
  }

  setDisabled(userId: number, disabled: boolean): Observable<UserSummary> {
    return this.http.patch<UserSummary>(`${API_URL}/admin/users/${userId}/${disabled ? 'disable' : 'enable'}`, {});
  }

  // PB-24: all donations, or only the given statuses
  getDonations(statuses: string[] = []): Observable<Donation[]> {
    const params = statuses.length ? new HttpParams().set('status', statuses.join(',')) : new HttpParams();
    return this.http.get<Donation[]>(`${API_URL}/admin/donations`, { params });
  }

  // PB-23: remove a problematic listing with a reason
  removeListing(donationId: number, reason: string): Observable<Donation> {
    return this.http.patch<Donation>(`${API_URL}/admin/donations/${donationId}/remove`, { reason });
  }

  // PB-25
  getDashboard(): Observable<Dashboard> {
    return this.http.get<Dashboard>(`${API_URL}/admin/dashboard`);
  }

  // PB-26
  getMonthlyReport(year: number): Observable<MonthlyReportRow[]> {
    return this.http.get<MonthlyReportRow[]>(`${API_URL}/admin/reports/monthly`, { params: { year } });
  }

  assignVolunteer(donationId: number, volunteerId: number): Observable<Assignment> {
    return this.http.post<Assignment>(`${API_URL}/admin/donations/${donationId}/assign`, { volunteerId });
  }
}
