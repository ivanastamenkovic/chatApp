import { environment } from '../../environments/environment';
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { User } from '../models/user.model';

@Injectable({
  providedIn: 'root'
})
export class AdminService {
  private apiUrl = `${environment.apiUrl}/api/admin`;

  constructor(private http: HttpClient) {}

  getPendingUsers(): Observable<User[]> {
    return this.http.get<User[]>(`${this.apiUrl}/pending`);
  }

  getActiveUsers(): Observable<User[]> {
    return this.http.get<User[]>(`${this.apiUrl}/active`);
  }

  approveUser(userId: number): Observable<User> {
    return this.http.put<User>(`${this.apiUrl}/approve/${userId}`, {});
  }

  rejectUser(userId: number): Observable<string> {
    return this.http.delete(`${this.apiUrl}/reject/${userId}`, { responseType: 'text' });
  }

  getBlockedUsers(): Observable<User[]> {
    return this.http.get<User[]>(`${this.apiUrl}/blocked`);
  }

  blockUser(userId: number, reason: string): Observable<User> {
    return this.http.put<User>(`${this.apiUrl}/block/${userId}?reason=${encodeURIComponent(reason)}`, {});
  }

  unblockUser(userId: number): Observable<User> {
    return this.http.put<User>(`${this.apiUrl}/unblock/${userId}`, {});
  }
}
