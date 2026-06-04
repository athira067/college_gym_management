import { Component } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent {
  email = '';
  password = '';
  errorMessage = '';
  successMessage = '';

  constructor(private router: Router) {}

  onSubmit() {
    this.errorMessage = '';
    this.successMessage = '';

    if (!this.email || !this.password) {
      this.errorMessage = 'Please enter both email and password.';
      return;
    }

    // Check if the email contains "trainer"
    if (this.email.toLowerCase().includes('trainer')) {
      this.successMessage = 'Access granted. Redirecting to Trainer Portal...';
      localStorage.setItem('user_role', 'trainer');
      localStorage.setItem('user_email', this.email);
      setTimeout(() => {
        this.router.navigate(['/trainer-dashboard']);
      }, 1200);
    } else {
      this.successMessage = 'Access granted. Redirecting to Member Portal...';
      localStorage.setItem('user_role', 'member');
      localStorage.setItem('user_email', this.email);
      setTimeout(() => {
        this.router.navigate(['/member-portal']);
      }, 1200);
    }
  }
}
