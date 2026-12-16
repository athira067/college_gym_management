import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { StaffSubscriptionComponent } from './pages/staff-subscription/staff-subscription.component';
const routes: Routes = [

  {
    path: 'staff-subscription',
    component: StaffSubscriptionComponent
  }

];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
