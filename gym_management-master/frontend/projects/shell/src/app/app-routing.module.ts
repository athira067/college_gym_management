import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { LoginComponent } from './login/login.component';
import { loadRemoteModule } from '@angular-architects/module-federation';

const routes: Routes = [
  { path: '', redirectTo: 'trainer-dashboard', pathMatch: 'full' },
  {
    path: 'trainer-dashboard',
    loadChildren: () =>
      loadRemoteModule({
        type: 'module',
        remoteEntry: 'http://localhost:4201/remoteEntry.js',
        exposedModule: './Module'
      }).then(m => m.TrainerPortalModule)
  },
  {
    path: 'member-portal',
    loadComponent: () => import('./member-portal-placeholder.component').then(c => c.MemberPortalPlaceholderComponent)
  },
  { path: '**', redirectTo: 'trainer-dashboard' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
