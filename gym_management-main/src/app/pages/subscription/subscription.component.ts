import { Component } from '@angular/core';
import { OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { SubscriptionService } from './subscription.service';
@Component({
  selector: 'app-subscription',
  templateUrl: './subscription.component.html',
  styleUrls: ['./subscription.component.css']
})
export class SubscriptionComponent implements OnInit {
  currentStep: number = 0;
  selectedPlan: 'yearly' | 'monthly' | null = null;
 selectedRate: string | null = null;
selectedPlanData: any = null;
subscription: any;
userStatus: string = 'PENDING_SUBSCRIPTION';
memberType: string = '';
currentPlanName: string = '';
previousPlans: any[] = [];
plans: any[] = [];
subscriberMonthlyFee: number = 0;
reviewData: any = null;
renewalData: any = null;
constructor(
  private subscriptionService: SubscriptionService,
  private http: HttpClient
) {}
ngOnInit(): void {
  

  const userId =
    localStorage.getItem('userId');
this.loadPlans();
  const email =
    localStorage.getItem('userEmail');

  this.http.get<any>(
    `http://localhost:8080/user/dashboard/${email}`
    
  )
 .subscribe(response => {

  console.log(
    'USER STATUS =',
    response.status
  );

 this.userStatus =
  response.status;

this.memberType =
  response.memberType;

console.log(
  'MEMBER TYPE =',
  this.memberType
);

console.log(
  'USER STATUS =',
  this.userStatus
);

console.log(
  'IS ACTIVE STAFF =',
  this.isActiveStaff
);

console.log(
  'IS NEW STAFF =',
  this.isNewStaff
);

  console.log(
    'MEMBER TYPE =',
    this.memberType
  );

  if (
    this.memberType === 'STAFF'
  ) {

    this.selectedPlan =
      'monthly';

  }
  
if (response.activeSubscription) {
if (response.activeSubscription) {

  this.subscriberMonthlyFee =
    response.activeSubscription.subscriptionFee;

  this.currentPlanName =
    response.activeSubscription.planName;

  console.log(
    'CURRENT PLAN =',
    this.currentPlanName
  );

}
    this.subscriberMonthlyFee =
      response.activeSubscription.subscriptionFee;

    console.log(
      'SUBSCRIBER MONTHLY FEE =',
      this.subscriberMonthlyFee
    );

  }
    // Load active subscription only for ACTIVE users
    if (
      userId &&
      this.userStatus === 'ACTIVE'
    ) {

      this.subscriptionService
        .getSubscription(userId)
        .subscribe(data => {

          console.log(
            'Subscription Data:',
            data
          );

          this.subscription = {

            ...data,

            startDate:
              data.startDate?.$date,

            endDate:
              data.endDate?.$date

          };

        });

    }

  });
  

  // Load previous plans

  if(userId){

    this.subscriptionService
      .getPreviousPlans(userId)
      .subscribe(data => {

        this.previousPlans =
          data.map(plan => ({

            ...plan,

            endDate:
              plan.endDate?.$date
              || plan.endDate

          }));

      });

  }

}
  selectPlan(plan: 'yearly' | 'monthly') {
    this.selectedPlan = plan;
  }

selectRate(rate: string) {
  

  this.selectedRate = rate;

  if(rate === 'Monthly Renewal'){

    this.selectedPlanData = {
      monthlyFee: this.subscriberMonthlyFee
    };

  } else {

    this.selectedPlanData =
      this.plans.find(
        p => p.planName === rate
      );

  }

  console.log(
    'SELECTED PLAN =',
    this.selectedPlanData
  );
}
loadReviewAndContinue() {

  const userId =
    localStorage.getItem('userId');

  const request = {

    userId: userId,

    planName: this.selectedRate,

    planType: this.selectedPlan

  };

  console.log(
    'REVIEW REQUEST =',
    request
  );

  this.subscriptionService
    .getReviewDetails(request)
    .subscribe({

      next: (response) => {

        console.log(
          'REVIEW RESPONSE =',
          response
        );

        this.reviewData =
          response;

        this.goToStep(3);

      },

      error: (err) => {

        console.log(err);

      }

    });

}
  goToStep(step: number) {
    if (step === 2) {
      this.selectedRate = null; // Clear active rate selection on entering step 2
      if (this.selectedPlan === null) {
        this.selectedPlan = 'monthly';
      }
    }
    this.currentStep = step;
  }
toggleRenew() {

  // New student with no subscription
  if (
    this.isStudent &&
    this.hasNoSubscription
  ) {

    this.selectedPlan = 'yearly';

    this.currentStep = 2;

    return;
  }

  if (this.currentStep === 0) {

    this.currentStep = 1;

  } else {

    this.currentStep = 0;

  }

}

 shouldCanContinueToReview(): boolean {

  return this.selectedRate !== null;

}
  loadPlans() {
    

  this.http.get<any[]>(

    'http://localhost:8080/trainer/plans'

  ).subscribe({

    next: (data) => {

      console.log("PLANS =", data);

      this.plans = data;
console.log("MONTHLY PLANS =", this.monthlyPlans);
console.log("YEARLY PLANS =", this.yearlyPlans);
    },

    error: (err) => {

      console.log(err);

    }

  });

}
get yearlyPlans() {

  return this.plans.filter(

    p =>
      p.planName.includes('Year')

  );

}

get monthlyPlans() {

  return this.plans.filter(

    p => p.planCategory === 'MONTHLY'

  );

}
get renewalFee() {
  return this.subscriberMonthlyFee;
}
getStudentMonthlyFee(): number {

  const plan = this.plans.find(

    p => p.planName === 'Student Monthly'

  );

  return plan ? plan.monthlyFee : 0;

}
get isStudent(): boolean {

  return this.memberType === 'STUDENT';

}

get isStaff(): boolean {

  return this.memberType === 'STAFF';

}
get isActiveStaff(): boolean {

  return (
    this.memberType === 'STAFF' &&
    this.userStatus === 'ACTIVE'
  );

}

get isNewStaff(): boolean {

  return (
    this.memberType === 'STAFF' &&
    this.userStatus === 'PENDING_SUBSCRIPTION'
  );

}


get hasYearlySubscription(): boolean {

  return (
    this.currentPlanName.includes('Year')
  );

}

get hasStudentMonthlySubscription(): boolean {

  return (
    this.currentPlanName ===
    'Student Monthly'
  );

}

get hasNoSubscription(): boolean {

  return !this.currentPlanName;

}



get isRenewing(): boolean {

  return this.currentStep > 0;

}
}
