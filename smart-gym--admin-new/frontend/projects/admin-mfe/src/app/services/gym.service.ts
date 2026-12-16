import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, of, BehaviorSubject } from 'rxjs';
import { delay, map } from 'rxjs/operators';

export interface DashboardStats {
  totalMembers: number;
  activeSubscriptions: number;
  monthlyRevenue: number;
  totalCheckIns: number;
  memberTypeDistribution: {
    students: number;
    staff: number;
  };
  subscriptionTypes: {
    monthly: number;
    annual: number;
  };
}

export interface ServicePlan {
  id?: string;

  serviceName: string;

  category: string;

  registrationFee: number;

  studentPrice: number;

  staffPrice: number;

  status: string;
}

export interface RevenueRecord {
  id: string;
  userName: string;
  userId: string;
  role: 'Student' | 'Staff';
  serviceName: string;
  paymentType: 'Cash' | 'UPI';
  paymentDate: string;
  paymentStatus: 'Paid' | 'Unpaid';
  amount: number;
}

@Injectable({
  providedIn: 'root'
})
export class GymService {
  // Backend Integration Placeholder:
  // In a production environment with MongoDB, you would inject HttpClient:
  // constructor(private http: HttpClient) {}
constructor(private http: HttpClient) {}

  

 

  

  // Subjects for reactive updates
 
  
 

  // --- Dashboard API Placeholders ---
 getDashboardStats(): Observable<DashboardStats> {
  return this.http.get<DashboardStats>(
    'http://localhost:8080/admin/dashboard'
  );
}
getSubscriptionPlans(): Observable<any[]> {
  return this.http.get<any[]>(
    'http://localhost:8080/admin/subscription-plans'
  );
}
  // --- Services API Placeholders ---
getServices(): Observable<ServicePlan[]> {
  return this.http
    .get<any[]>('http://localhost:8080/admin/subscription-plans')
    .pipe(
      map(plans => {
        console.log("API DATA:", plans);

        return plans.map(plan => ({
          id: plan.planId,
          serviceName: plan.planName,
          category: plan.planCategory || plan.subscriptionType,
          registrationFee: plan.registrationFee,
          studentPrice: plan.applicableFor === 'STUDENT'
            ? plan.monthlyFee
            : 0,
          staffPrice: plan.applicableFor === 'STAFF'
            ? plan.monthlyFee
            : 0,
          status: plan.status
        }));
      })
    );
}

  addService(service: Omit<ServicePlan, 'id'>): Observable<ServicePlan> {
  return this.http.post<ServicePlan>(
    'http://localhost:8080/admin/subscription-plans',
    service
  );
}

 updateService(id: string, updatedFields: Partial<ServicePlan>): Observable<ServicePlan> {
  return this.http.put<ServicePlan>(
    `http://localhost:8080/admin/subscription-plans/${id}`,
    updatedFields
  );
}

 deleteService(id: string): Observable<boolean> {
  return this.http.delete<boolean>(
    `http://localhost:8080/admin/subscription-plans/${id}`
  );
}

  // --- Revenue API Placeholders ---
 getRevenueRecords(): Observable<RevenueRecord[]> {
  return this.http.get<RevenueRecord[]>(
    'http://localhost:8080/admin/revenue'
  );
}

 
}
