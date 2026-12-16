import { Component, OnInit } from '@angular/core';
import { DashboardService, DashboardStats, GymActivity } from './dashboard.service';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit {
  stats: DashboardStats = {
    totalMembers: 0,
    todayCheckins: 0,
    currentlyInside: 0,
    overdueMembers: 0
  };

  activities: GymActivity[] = [];
  searchQuery = '';
  memberIdInput = '';
  checkInMessage = '';
  checkInSuccess = true;

  constructor(
    private dashboardService: DashboardService
  ) {}

  ngOnInit(): void {
    this.loadData();
  }

  loadData(): void {
    this.dashboardService.getStats().subscribe(stats => {
      this.stats = stats;
    });

   this.dashboardService.getActivities().subscribe(activities => {

  console.log("Activities Count:", activities.length);

  console.log(activities);

  this.activities = activities;

});

  }

  get filteredActivities(): GymActivity[] {
    if (!this.searchQuery.trim()) {
      return this.activities;
    }
    const query = this.searchQuery.toLowerCase();
    return this.activities.filter(activity =>

  activity.name.toLowerCase().includes(query) ||

  activity.userId.toLowerCase().includes(query) ||

  activity.memberType.toLowerCase().includes(query)

);
  }

  onCheckIn(): void {

  this.clearMessages();

  if (!this.memberIdInput.trim()) {
    this.checkInMessage = 'Please enter a valid Member ID';
    this.checkInSuccess = false;
    return;
  }

  this.dashboardService.checkIn(this.memberIdInput.trim()).subscribe({

next: (res) => {

  this.checkInMessage = res.message;

  this.checkInSuccess = res.success !== false;

  if (this.checkInSuccess) {
    this.memberIdInput = '';
    this.loadData();
  }
},

  error: (err) => {

    console.log("CHECKIN ERROR =", err);

    this.checkInSuccess = false;

    this.checkInMessage =
      err.error?.message ||
      "ALREADY USED GYM TODAY";
  }
});
}

  onCheckOut(): void {
    this.clearMessages();
    if (!this.memberIdInput.trim()) {
      this.checkInMessage = 'Please enter a valid Member ID';
      this.checkInSuccess = false;
      return;
    }

    this.dashboardService.checkOut(this.memberIdInput.trim()).subscribe(res => {
      this.checkInMessage = res.message;
      this.checkInSuccess = res.success;
      if (res.success) {
        this.memberIdInput = '';
        this.loadData();
      }
    });
  }

  clearMessages(): void {
  this.checkInMessage = '';
}

formatDuration(minutes: number): string {

  if (!minutes) {
    return '0m';
  }

  const hours = Math.floor(minutes / 60);

  const remainingMinutes = minutes % 60;

  if (hours === 0) {
    return `${remainingMinutes}m`;
  }

  return `${hours}h ${remainingMinutes}m`;

}

}
