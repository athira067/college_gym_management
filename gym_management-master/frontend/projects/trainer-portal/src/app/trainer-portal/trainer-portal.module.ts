import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClientModule } from '@angular/common/http';

import { TrainerPortalRoutingModule } from './trainer-portal-routing.module';
import { TrainerPortalComponent } from './trainer-portal.component';
import { DashboardComponent } from './dashboard/dashboard.component';
import { AddSubscriptionComponent } from './add-subscription/add-subscription.component';
import { ReportsComponent } from './reports/reports.component';

@NgModule({
  declarations: [
    TrainerPortalComponent,
    DashboardComponent,
    AddSubscriptionComponent,
    ReportsComponent
  ],
  imports: [
    CommonModule,
    TrainerPortalRoutingModule,
    FormsModule,
    HttpClientModule
  ]
})
export class TrainerPortalModule { }
