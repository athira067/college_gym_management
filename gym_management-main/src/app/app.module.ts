import { NgModule } from '@angular/core';

import { BrowserModule } from '@angular/platform-browser';
import { HttpClientModule } from '@angular/common/http';
import { AppRoutingModule } from './app-routing.module';
import { FormsModule } from '@angular/forms';
import { AppComponent } from './app.component';
import { CommonModule } from '@angular/common';

import { NgChartsModule } from 'ng2-charts';

import {
  LucideAngularModule,
  LayoutDashboard,
  CreditCard,
  CalendarDays,
  LogOut
} from 'lucide-angular';

import { MemberDashboardComponent } from './pages/member-dashboard/member-dashboard.component';
import { SidebarComponent } from './components/sidebar/sidebar.component';
import { WelcomeBannerComponent } from './components/welcome-banner/welcome-banner.component';
import { StatCardComponent } from './components/stat-card/stat-card.component';
import { WeeklyChartComponent } from './components/weekly-chart/weekly-chart.component';
import { MembershipCardComponent } from './components/membership-card/membership-card.component';
import { SubscriptionComponent } from './pages/subscription/subscription.component';
import { LoginComponent } from './pages/login/login.component';
import { AttendanceComponent } from './pages/attendance/attendance.component';
import { StaffSubscriptionComponent } from './pages/staff-subscription/staff-subscription.component';

@NgModule({
  declarations: [
    AppComponent,
    MemberDashboardComponent,
    SidebarComponent,
    WelcomeBannerComponent,
    StatCardComponent,
    WeeklyChartComponent,
    MembershipCardComponent,
    SubscriptionComponent,
    LoginComponent,
    AttendanceComponent,
    StaffSubscriptionComponent
  ],

  imports: [
  BrowserModule,
  AppRoutingModule,
  FormsModule,
  CommonModule,
  HttpClientModule,
    NgChartsModule,

    LucideAngularModule.pick({
      LayoutDashboard,
      CreditCard,
      CalendarDays,
      LogOut
    })

  ],

  providers: [],

  bootstrap: [AppComponent]

})

export class AppModule { }