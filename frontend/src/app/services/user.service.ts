import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from '../api';
import { Profile } from '../models';

@Injectable({ providedIn: 'root' })
export class UserService {
  constructor(private http: HttpClient) {}

  getMyProfile(): Observable<Profile> {
    return this.http.get<Profile>(`${API_URL}/users/me`);
  }

  updateMyProfile(data: { name: string; phone: string | null; address: string | null; licenseNo: string | null }): Observable<Profile> {
    return this.http.put<Profile>(`${API_URL}/users/me`, data);
  }
}
