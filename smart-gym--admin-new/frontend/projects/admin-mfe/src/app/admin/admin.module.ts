import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClientModule } from '@angular/common/http';

import { AdminRoutingModule } from './admin-routing.module';
import { DashboardComponent } from './dashboard/dashboard.component';
import { ManageServicesComponent } from './manage-services/manage-services.component';
import { MonthlyRevenueComponent } from './monthly-revenue/monthly-revenue.component';

@NgModule({
  declarations: [
    DashboardComponent,
    ManageServicesComponent,
    MonthlyRevenueComponent
  ],
  imports: [
    CommonModule,
    FormsModule,
    AdminRoutingModule,
    HttpClientModule
  ]
})
export class AdminModule { }