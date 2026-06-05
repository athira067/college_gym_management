import { Component } from '@angular/core';
import { OnInit } from '@angular/core';
import { SubscriptionService } from './subscription.service';
@Component({
  selector: 'app-subscription',
  templateUrl: './subscription.component.html',
  styleUrls: ['./subscription.component.css']
})
export class SubscriptionComponent implements OnInit {
  currentStep: number = 0;
  selectedPlan: 'yearly' | 'monthly' | null = null;
  selectedRate: 'monthly-subscriber' | 'staff' | 'non-sub' | '1-year' | '2-year' | '3-year' | null = null;
subscription: any;
constructor(
  
  private subscriptionService: SubscriptionService
) {}
ngOnInit(): void {

  const userId = localStorage.getItem('userId');

  if (userId) {

   this.subscriptionService
  .getSubscription(userId)
  .subscribe(data => {

    console.log('Subscription Data:', data);
console.log('End Date Value:', data.endDate);
    console.log('Current Plan:', data.currentPlan);

    console.log('End Date:', data.currentPlan?.endDate);

    this.subscription = {
  ...data,
  startDate: data.startDate?.$date,
  endDate: data.endDate?.$date
};

  });
  }

}
  selectPlan(plan: 'yearly' | 'monthly') {
    this.selectedPlan = plan;
  }

  selectRate(rate: 'monthly-subscriber' | 'staff' | 'non-sub' | '1-year' | '2-year' | '3-year') {
    this.selectedRate = rate;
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
    if (this.currentStep === 0) {
      this.currentStep = 1;
    } else {
      this.currentStep = 0;
    }
  }

  shouldCanContinueToReview(): boolean {
    if (this.selectedPlan === 'yearly' && this.selectedRate === '1-year') {
      return true;
    }
    if (this.selectedPlan === 'monthly' && (this.selectedRate === 'monthly-subscriber' || this.selectedRate === 'staff')) {
      return true;
    }
    return false;
  }

  get isRenewing(): boolean {
    return this.currentStep > 0;
  }
}
