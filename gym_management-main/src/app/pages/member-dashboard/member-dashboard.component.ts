import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { DashboardService } from './dashboard.service';

@Component({
  selector: 'app-member-dashboard',
  templateUrl: './member-dashboard.component.html',
  styleUrls: ['./member-dashboard.component.css']
})
export class MemberDashboardComponent implements OnInit {
  weeklyAttendance = [0, 0, 0, 0, 0, 0, 0];

  userName: string = '';

  subscription: any;
userStatus: string = 'PENDING';

  totalVisits: number = 0;
monthlyVisits: number = 0;
avgDuration: number = 0;
currentlyInside = 0;
  constructor(
  private http: HttpClient,
  private dashboardService: DashboardService
) {}
  ngOnInit(): void {
    const userId =
localStorage.getItem('userId');


  this.userName =
    localStorage.getItem('userName') || '';

  const email =
    localStorage.getItem('userEmail');

this.http.get(`http://localhost:8080/user/dashboard/${email}`).subscribe((response: any) => {

    console.log('Dashboard Response', response);

    this.userStatus = response.status;
if (this.userStatus !== 'ACTIVE') {

  this.totalVisits = 0;
  this.monthlyVisits = 0;
  this.avgDuration = 0;

}
    console.log('USER STATUS = ', this.userStatus);

    this.subscription = response.activeSubscription;

    // Convert MongoDB date objects into strings Angular can use
    if (this.subscription?.startDate?.$date) {
      this.subscription.startDate = this.subscription.startDate.$date;
    }

    if (this.subscription?.endDate?.$date) {
      this.subscription.endDate = this.subscription.endDate.$date;
    }

    console.log('Subscription Full Data:', JSON.stringify(this.subscription, null, 2));

    this.totalVisits = response.dashboardSnapShot.totalVisits;
    this.monthlyVisits = response.dashboardSnapShot.monthlyVisits;
    this.avgDuration = response.dashboardSnapShot.avgDurationMinutes;
if (this.userStatus === 'ACTIVE' && userId) {

  this.dashboardService
    .getWeeklyAttendance(userId)
    .subscribe((data: any) => {

      this.weeklyAttendance = [
        data.monday,
        data.tuesday,
        data.wednesday,
        data.thursday,
        data.friday,
        data.saturday,
        data.sunday
      ];

      this.createChart();

    });

}
else {

  this.weeklyAttendance =
    [0, 0, 0, 0, 0, 0, 0];

}
    console.log('Total Visits = ', this.totalVisits);
    console.log('Monthly Visits = ', this.monthlyVisits);
    console.log('Average Duration = ', this.avgDuration);
  });
  this.http.get<any>(
  'http://localhost:8080/trainer/dashboard'
).subscribe({

  next: (data) => {

    this.currentlyInside =
      data.currentlyInside;

    console.log(
      'Currently Inside = ',
      this.currentlyInside
    );

  },

  error: (err) => {

    console.error(
      'Currently Inside API Error',
      err
    );

  }

});
}

  createChart(): void {
    // Chart setup placeholder; implement chart rendering here if needed.
  }

}
