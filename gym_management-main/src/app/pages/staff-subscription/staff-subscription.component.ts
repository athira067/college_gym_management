import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-staff-subscription',
  templateUrl: './staff-subscription.component.html',
  styleUrls: ['./staff-subscription.component.css']
})
export class StaffSubscriptionComponent implements OnInit {

  selectedPlan = false;

  monthlyFee: number = 0;

  staffPlan: any = null;

  constructor(
    private http: HttpClient
  ) {}

  ngOnInit(): void {

    this.loadStaffPlan();

  }

  selectPlan() {

    this.selectedPlan = true;

    console.log(
      'STAFF PLAN SELECTED'
    );

  }

  loadStaffPlan() {

    this.http.get<any[]>(
      'http://localhost:8080/trainer/plans'
    )
    .subscribe({

      next: (data) => {

        console.log(
          'PLANS =',
          data
        );

        this.staffPlan =
          data.find(
            p => p.planName === 'Staff Monthly'
          );

        if (this.staffPlan) {

          this.monthlyFee =
            this.staffPlan.monthlyFee;

          console.log(
            'STAFF MONTHLY FEE =',
            this.monthlyFee
          );

        }

      },

      error: (err) => {

        console.log(err);

      }

    });

  }

}