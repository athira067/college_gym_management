import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface AttendanceRecord {
  userId: string;
  date?: string;
  checkInTime?: string;
  checkOutTime?: string;
  durationMinutes?: number;
}

@Injectable({
  providedIn: 'root'
})
export class AttendanceService {
  private apiUrl = 'http://localhost:8080/user';

  constructor(private http: HttpClient) { }

  getUserAttendance(userId: string): Observable<AttendanceRecord[]> {
    return this.http.get<AttendanceRecord[]>(`${this.apiUrl}/attendance/${userId}`);
  }
}
