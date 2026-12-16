import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface WeeklyAttendance {
  monday: number;
  tuesday: number;
  wednesday: number;
  thursday: number;
  friday: number;
  saturday: number;
  sunday: number;
}

@Injectable({
  providedIn: 'root'
})
export class DashboardService {
  private apiUrl = 'http://localhost:8080/user';

  constructor(private http: HttpClient) {}

  getWeeklyAttendance(userId: string): Observable<WeeklyAttendance> {
    return this.http.get<WeeklyAttendance>(`${this.apiUrl}/dashboard/weekly-attendance/${userId}`);
  }
}
