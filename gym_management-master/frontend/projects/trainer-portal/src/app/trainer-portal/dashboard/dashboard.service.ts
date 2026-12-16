import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, of } from 'rxjs';
import { catchError } from 'rxjs/operators';

export interface DashboardStats {
  totalMembers: number;
  todayCheckins: number;
  currentlyInside: number;
  overdueMembers: number;
}

export interface GymActivity {

  userId: string;

  name: string;

  memberType: string;

  checkInTime: string;

  checkOutTime: string;

  durationMinutes: number;

  expectedOutTime: string;

  status: string;

  overdueStatus: boolean;

}

@Injectable({
  providedIn: 'root'
})
export class DashboardService {
  private apiUrl = 'http://localhost:8080/api';

  // Fallback mock data matching the user's screenshot exactly
  private mockStats: DashboardStats = {
    totalMembers: 1248,
    todayCheckins: 342,
    currentlyInside: 48,
    overdueMembers: 3
  };

private mockActivities: GymActivity[] = [
  {
    userId: '22MCA004',
    name: 'Joyal Saji',
    memberType: 'STUDENT',
    checkInTime: new Date().toISOString(),
    checkOutTime: '',
    durationMinutes: 105,
    expectedOutTime: new Date().toISOString(),
    status: 'INSIDE',
    overdueStatus: false
  }
];

  constructor(private http: HttpClient) {}

  getStats(): Observable<DashboardStats> {

  return this.http.get<DashboardStats>(
    'http://localhost:8080/trainer/dashboard'
  );

}

 getActivities(): Observable<any[]> {

  return this.http.get<any[]>(
    'http://localhost:8080/attendance/today'
  );

}

 checkIn(userId: string): Observable<any> {

  return this.http.post(

    'http://localhost:8080/trainer/checkin',

    {
      userId: userId
    }

  );

}

  checkOut(userId: string): Observable<any> {

  return this.http.post(

    'http://localhost:8080/trainer/checkout',

    {
      userId: userId
    }

  );

}
getUserByEmail(email: string): Observable<any> {

  return this.http.get<any>(
    `http://localhost:8080/user/by-email/${email}`
  );

}
}
