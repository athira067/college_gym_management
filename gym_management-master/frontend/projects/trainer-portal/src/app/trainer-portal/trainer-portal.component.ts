import { Component } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-trainer-portal-layout',
  templateUrl: './trainer-portal.component.html',
  styleUrls: []
})
export class TrainerPortalComponent {
  constructor(private router: Router) {}

  logout(): void {
    localStorage.clear();
    // Redirect to login page in host shell
    this.router.navigate(['/login']);
  }
}
