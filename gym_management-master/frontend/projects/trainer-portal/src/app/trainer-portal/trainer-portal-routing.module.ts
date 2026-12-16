import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { TrainerPortalComponent } from './trainer-portal.component';
import { DashboardComponent } from './dashboard/dashboard.component';
import { AddSubscriptionComponent } from './add-subscription/add-subscription.component';
import { ReportsComponent } from './reports/reports.component';
import { CheckInOutComponent } from './check-in-out/check-in-out.component';
const routes: Routes = [
  {
    path: '',
    component: TrainerPortalComponent,
    children: [
      { path: '', component: DashboardComponent },
      { path: 'add-subscription', component: AddSubscriptionComponent },
      { path: 'reports', component: ReportsComponent },
      { path: 'check-in-out', component: CheckInOutComponent }
    ]
  }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class TrainerPortalRoutingModule { }
