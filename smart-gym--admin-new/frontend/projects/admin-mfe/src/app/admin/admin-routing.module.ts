import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { DashboardComponent } from './dashboard/dashboard.component';
import { ManageServicesComponent } from './manage-services/manage-services.component';
import { MonthlyRevenueComponent } from './monthly-revenue/monthly-revenue.component';

const routes: Routes = [
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
  { path: 'dashboard', component: DashboardComponent },
  { path: 'manage-services', component: ManageServicesComponent },
  { path: 'monthly-revenue', component: MonthlyRevenueComponent }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class AdminRoutingModule { }
