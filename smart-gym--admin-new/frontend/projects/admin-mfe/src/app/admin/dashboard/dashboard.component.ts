import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { GymService, DashboardStats } from '../../services/gym.service';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit {
  stats!: DashboardStats;
  loading = true;
studentPercentage = 0;
staffPercentage = 0;

monthlyBarHeight = 0;
annualBarHeight = 0;
  constructor(
    private gymService: GymService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.gymService.getDashboardStats().subscribe({
     next: (data) => {

  this.stats = data;

  // ===== Member Distribution =====
  const students = data.memberTypeDistribution.students;
  const staff = data.memberTypeDistribution.staff;

  const totalMembers = students + staff;

  this.studentPercentage =
    totalMembers > 0 ? (students / totalMembers) * 100 : 0;

  this.staffPercentage =
    totalMembers > 0 ? (staff / totalMembers) * 100 : 0;

  // ===== Subscription Types =====
  const monthly = data.subscriptionTypes.monthly;
  const annual = data.subscriptionTypes.annual;

  const max = Math.max(monthly, annual);

  this.monthlyBarHeight =
    max > 0 ? (monthly / max) * 100 : 0;

  this.annualBarHeight =
    max > 0 ? (annual / max) * 100 : 0;

  this.loading = false;

},
      error: (err) => {
        console.error('Failed to load dashboard stats', err);
        this.loading = false;
      }
    });
  }

  navigateToRevenue(): void {
    this.router.navigate(['/monthly-revenue']);
  }
}
