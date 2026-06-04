import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, of } from 'rxjs';
import { catchError, map } from 'rxjs/operators';

export interface ReportItem {
  id?: string;
  memberId: string;
  memberName: string;
  registrationId: string;
  role: string;          // "Student" | "Staff"
  planName: string;      // "Annual Plan" | "Monthly Plan"
  serviceType: string;   // "Personal Training" | "Gym Access" | "Weight Loss" | "Weight Gain, PT"
  startDate: string;     // format: "Jan 12, 2026"
  endDate: string;       // format: "Jan 12, 2027"
  totalVisits: number;
  paymentStatus: 'Paid' | 'Pending' | 'Expired';
  amountPaid: number;
}

export interface ReportStats {
  totalMembers: number;
  activeSubscriptions: number;
  expiredSubscriptions: number;
  monthlyRevenue: number;
}

@Injectable({
  providedIn: 'root'
})
export class ReportsService {
 private apiUrl = 'http://localhost:8080';

  // Mock data representing the exact items in the user screenshot
  private mockReports: ReportItem[] = [
    {
      memberId: 'M105',
      memberName: 'Amal Martin',
      registrationId: '22MCA04',
      role: 'Student',
      planName: 'Annual Plan',
      serviceType: 'Personal Training',
      startDate: 'Jan 12, 2026',
      endDate: 'Jan 12, 2027',
      totalVisits: 145,
      paymentStatus: 'Paid',
      amountPaid: 800
    },
    {
      memberId: 'M101',
      memberName: 'Joyal Saji',
      registrationId: '22MCA04',
      role: 'Student',
      planName: 'Monthly Plan',
      serviceType: 'Gym Access',
      startDate: 'Oct 01, 2026',
      endDate: 'Nov 01, 2026',
      totalVisits: 12,
      paymentStatus: 'Paid',
      amountPaid: 600
    },
    {
      memberId: 'M106',
      memberName: 'Pranav Venu',
      registrationId: 'KJ22F0192',
      role: 'Staff',
      planName: 'Monthly Plan',
      serviceType: 'Weight Gain, PT',
      startDate: 'Sep 15, 2026',
      endDate: 'Oct 15, 2026',
      totalVisits: 28,
      paymentStatus: 'Paid',
      amountPaid: 600
    },
    {
      memberId: 'M102',
      memberName: 'Basil Lal',
      registrationId: 'KJ22F0192',
      role: 'Staff',
      planName: 'Annual Plan',
      serviceType: 'Weight Loss',
      startDate: 'Mar 05, 2026',
      endDate: 'Mar 05, 2027',
      totalVisits: 89,
      paymentStatus: 'Paid',
      amountPaid: 800
    },
    {
      memberId: 'M107',
      memberName: 'Avin Saji',
      registrationId: '22MCA04',
      role: 'Student',
      planName: 'Monthly Plan',
      serviceType: 'Gym Access',
      startDate: 'Oct 20, 2026',
      endDate: 'Nov 20, 2026',
      totalVisits: 4,
      paymentStatus: 'Paid',
      amountPaid: 600
    },
    {
      memberId: 'M103',
      memberName: 'Arjun GK',
      registrationId: '22MCA04',
      role: 'Student',
      planName: 'Monthly Plan',
      serviceType: 'Gym Access',
      startDate: 'Sep 01, 2026',
      endDate: 'Oct 01, 2026',
      totalVisits: 42,
      paymentStatus: 'Expired',
      amountPaid: 600
    },
    {
      memberId: 'M104',
      memberName: 'Dewang Krishna',
      registrationId: '22MCA04',
      role: 'Student',
      planName: 'Annual Plan',
      serviceType: 'Weight Loss',
      startDate: 'Feb 10, 2026',
      endDate: 'Feb 10, 2027',
      totalVisits: 110,
      paymentStatus: 'Paid',
      amountPaid: 800
    },
    {
      memberId: 'M108',
      memberName: 'Rohan Sharma',
      registrationId: 'KJ22F0205',
      role: 'Staff',
      planName: 'Monthly Plan',
      serviceType: 'Yoga',
      startDate: 'May 05, 2026',
      endDate: 'Jun 05, 2026',
      totalVisits: 15,
      paymentStatus: 'Pending',
      amountPaid: 600
    }
  ];

  private mockStats: ReportStats = {
    totalMembers: 1248,
    activeSubscriptions: 1180,
    expiredSubscriptions: 65,
    monthlyRevenue: 94800
  };

  constructor(private http: HttpClient) {}

  getReports(): Observable<ReportItem[]> {
    return this.http.get<ReportItem[]>(
  `${this.apiUrl}/trainer/reports`
).pipe(
      // Ensure backend data adapts correctly to matches frontend expectations if needed
     map((items: any[]) => {

  if (!items || items.length === 0) {
    throw new Error('Empty response');
  }

  return items.map((item: any) => ({

    memberId: item.userId || '',

    memberName: item.name || '',

    registrationId: item.userId || '',

    role: item.memberType || '',

    planName:
      item.activeSubscription?.planName || '',

    serviceType: 'Gym Access',

    startDate:
  item.activeSubscription?.startDate?.$date ||
  item.activeSubscription?.startDate ||
  '',

endDate:
  item.activeSubscription?.endDate?.$date ||
  item.activeSubscription?.endDate ||
  '',

    totalVisits:
      item.dashboardSnapShot?.totalVisits || 0,

    paymentStatus: 'Paid' as 'Paid',

    amountPaid:
      item.activeSubscription?.subscriptionFee || 0

  }));

}),
      catchError(() => {
        console.warn('Backend reports API disconnected. Falling back to mock report data.');
        return of(this.mockReports);
      })
    );
  }

  getStats(): Observable<ReportStats> {
    return this.http.get<ReportStats>(`${this.apiUrl}/reports/stats`).pipe(
      catchError(() => {
        console.warn('Backend reports stats API disconnected. Falling back to mock report stats.');
        // Calculate based on mock stats
        return of(this.mockStats);
      })
    );
  }
}
