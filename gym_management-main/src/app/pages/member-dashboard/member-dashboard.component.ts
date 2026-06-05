import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
@Component({
  selector: 'app-member-dashboard',
  templateUrl: './member-dashboard.component.html',
  styleUrls: ['./member-dashboard.component.css']
})
export class MemberDashboardComponent implements OnInit {

  userName: string = '';

  subscription: any;

  totalVisits: number = 0;
monthlyVisits: number = 0;
avgDuration: number = 0;
  constructor(
    private http: HttpClient
  ) {}
  ngOnInit(): void {

  this.userName =
    localStorage.getItem('userName') || '';

  const email =
    localStorage.getItem('userEmail');

  this.http.get(

    `http://localhost:8080/user/dashboard/${email}`

  ).subscribe(

    (response: any) => {

  console.log(
    'Dashboard Response',
    response
  );

  this.subscription =
    response.activeSubscription;

  this.totalVisits =
    response.dashboardSnapShot.totalVisits;
    this.monthlyVisits =
  response.dashboardSnapShot.monthlyVisits;
  this.avgDuration =
  response.dashboardSnapShot.avgDurationMinutes;

  console.log(
    'Total Visits = ',
    this.totalVisits
  );
  console.log(
  'Monthly Visits = ',
  this.monthlyVisits
);
console.log(
  'Average Duration = ',
  this.avgDuration
);

}

  );

}

}
