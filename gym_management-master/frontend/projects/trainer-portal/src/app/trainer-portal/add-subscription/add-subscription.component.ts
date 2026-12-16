import { Component, OnInit, OnDestroy } from '@angular/core';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-add-subscription',
  templateUrl: './add-subscription.component.html',
  styleUrls: []
})
export class AddSubscriptionComponent implements OnInit, OnDestroy {

  plans: any[] = [];

  selectedPlan: any = null;

  viewMode: 'select' | 'member' | 'subscription' = 'member';

  showSuccessToast = false;

  successMessage = '';

  member = {
    email: '',
    role: 'Student',
    firstName: '',
    lastName: '',
    plan: '1 Year'
  };

  subscription = {
    email: '',
    role: '',
    firstName: '',
    lastName: '',
    plan: '1 Year'
  };

  constructor(private http: HttpClient) {}

  ngOnInit(): void {

    this.loadPlans();

  }

  ngOnDestroy(): void {}

  showMemberForm(): void {

    this.viewMode = 'member';

  }

  showSubscriptionForm(): void {

    this.viewMode = 'subscription';

  }

 onMemberPlanChange(newPlan: string): void {

  console.log('PLAN SELECTED = ', newPlan);

}

  goBack(): void {

    this.viewMode = 'member';

  }

  loadPlans() {

    this.http.get<any[]>(
      'http://localhost:8080/trainer/plans'
    )
    .subscribe({

      next: (data) => {

  console.log('PLANS =', data);

  this.plans = data;

  console.log('PLANS LENGTH =', this.plans.length);

},

      error: (err) => {

        console.log(err);

      }

    });

  }

  selectPlan(plan: any) {

    this.selectedPlan = plan;

    this.member.plan = plan.planName;

    console.log('SELECTED PLAN =', plan);

  }

  fetchUserDetails() {

    if (!this.member.email) {

      return;

    }

    this.http.get<any>(
      `http://localhost:8080/trainer/member/${this.member.email}`
    )
    .subscribe({

      next: (user) => {

        console.log('USER =', user);

        const fullName = user.name || '';

        const parts = fullName.split(' ');

        this.member.firstName = parts[0] || '';

        this.member.lastName = parts.slice(1).join(' ') || '';

      },

      error: (err) => {

        console.log(err);

        this.member.firstName = '';

        this.member.lastName = '';

      }

    });

  }

  collectCash(): void {

  alert('Collect Cash Clicked');
console.log('COLLECT CASH CLICKED');
console.log('MEMBER PLAN = ', this.member.plan);
  console.log('SELECTED PLAN = ', this.selectedPlan);
if (!this.selectedPlan && this.member.plan) {

  this.selectedPlan = this.plans.find(
    p => p.planName === this.member.plan
  );

  console.log(
    'AUTO SELECTED PLAN =',
    this.selectedPlan
  );

}
 const planName =
  this.selectedPlan?.planName || this.member.plan;

if (!planName) {
  alert('Please select a plan');
  return;
}
    if (!this.member.plan) {
  alert('Please select a plan');
  return;
}

    console.log('SENDING TO BACKEND');

console.log({
  email: this.member.email,
  planName: this.selectedPlan?.planName || this.member.plan
});
    const requestBody = {
  email: this.member.email,
  planName: this.selectedPlan?.planName || this.member.plan
};

console.log('REQUEST BODY = ', requestBody);

this.http.post(
  'http://localhost:8080/trainer/cash-subscription',
  requestBody
).subscribe({

      next: (response) => {

  console.log('BACKEND RESPONSE = ', response);

  alert('Cash Collected Successfully');

  this.successMessage =
    'Cash Collected Successfully';

  this.showSuccessToast = true;

  setTimeout(() => {

    this.showSuccessToast = false;

    this.member = {
      email: '',
      role: 'Student',
      firstName: '',
      lastName: '',
      plan: '1 Year'
    };

    this.selectedPlan = null;

  }, 3000);

},

      error: (err) => {

  console.error('BACKEND ERROR = ', err);

  alert(
    err.error?.message ||
    err.error ||
    'Failed to save subscription'
  );

}

    });

  }

}