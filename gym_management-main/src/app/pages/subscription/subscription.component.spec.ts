import { ComponentFixture, TestBed } from '@angular/core/testing';
import { SubscriptionComponent } from './subscription.component';
import { NO_ERRORS_SCHEMA } from '@angular/core';

describe('SubscriptionComponent', () => {
  let component: SubscriptionComponent;
  let fixture: ComponentFixture<SubscriptionComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [SubscriptionComponent],
      schemas: [NO_ERRORS_SCHEMA]
    });
    fixture = TestBed.createComponent(SubscriptionComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create the subscription component', () => {
    expect(component).toBeTruthy();
    expect(component.currentStep).toBe(0);
  });

  it('should toggle renewal state', () => {
    expect(component.currentStep).toBe(0);
    expect(component.isRenewing).toBe(false);
    
    component.toggleRenew();
    expect(component.currentStep).toBe(1);
    expect(component.isRenewing).toBe(true);

    component.toggleRenew();
    expect(component.currentStep).toBe(0);
    expect(component.isRenewing).toBe(false);
  });

  it('should clear selectedRate on entering step 2', () => {
    component.selectedPlan = 'yearly';
    component.selectedRate = '1-year';
    
    component.goToStep(2);
    expect(component.selectedRate).toBeNull();
    expect(component.currentStep).toBe(2);
  });

  it('should default selectedPlan to monthly on step 2 if plan is null', () => {
    component.selectedPlan = null;
    component.goToStep(2);
    expect(component.selectedPlan).toBe('monthly');
  });

  it('should validate if user can continue to review based on rates and plan', () => {
    // Case 1: Yearly plan with 1-year rate
    component.selectedPlan = 'yearly';
    component.selectedRate = '1-year';
    expect(component.shouldCanContinueToReview()).toBe(true);

    // Case 2: Yearly plan with other rate (e.g. 2-year or null)
    component.selectedRate = '2-year';
    expect(component.shouldCanContinueToReview()).toBe(false);
    component.selectedRate = null;
    expect(component.shouldCanContinueToReview()).toBe(false);

    // Case 3: Monthly plan with subscriber rate
    component.selectedPlan = 'monthly';
    component.selectedRate = 'monthly-subscriber';
    expect(component.shouldCanContinueToReview()).toBe(true);

    // Case 4: Monthly plan with staff rate
    component.selectedRate = 'staff';
    expect(component.shouldCanContinueToReview()).toBe(true);

    // Case 5: Monthly plan with non-sub rate
    component.selectedRate = 'non-sub';
    expect(component.shouldCanContinueToReview()).toBe(false);
  });
});
