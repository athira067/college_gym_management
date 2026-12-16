import { Component } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent {

  email: string = '';
  otpCode: string = '';
  otpSent: boolean = false;
  errorMessage: string = '';
remainingTime: number = 180; // 3 minutes
timer: any;
otpExpired: boolean = false;
  constructor(
    private authService: AuthService,
    private http: HttpClient
  ) {}

  // =========================
  // SEND OTP
  // =========================

  sendOtp() {

    if (!this.email.trim()) {

      this.errorMessage =
        'Please enter email';

      return;

    }

    this.http.post(

      'http://localhost:8080/send-otp',

      {
        email: this.email
      }

    ).subscribe({

      next: (response: any) => {

        console.log(
          'OTP API SUCCESS'
        );

        console.log(response);

        // SHOW OTP PAGE
        this.otpSent = true;
 this.startOtpTimer(); 
        this.errorMessage = '';

      },

      error: (error) => {

        console.log(error);

        this.errorMessage =
          'Failed to send OTP';

      }

    });

  }

  // =========================
  // BACK TO EMAIL
  // =========================

  backToEmail() {

    this.otpSent = false;

    this.otpCode = '';

    this.errorMessage = '';
 this.otpExpired = false;
  this.remainingTime = 180;

  if (this.timer) {
    clearInterval(this.timer);
  }
  }

  // =========================
  // VERIFY OTP
  // =========================

  verifyOtp() {
if (this.otpExpired) {

  this.errorMessage = 'OTP has expired. Please resend OTP.';
  return;

}
    this.http.post(

      'http://localhost:8080/verify-otp',

      {
        email: this.email,
        otp: this.otpCode
      }

    ).subscribe({

      next: (response: any) => {

        console.log(
          'OTP VERIFIED'
        );

        console.log(
  'FULL RESPONSE =',
  JSON.stringify(response)
);


        // STORE USER DATA

        // STORE USER DATA

localStorage.setItem(
  'userName',
  response.name
);

localStorage.setItem(
  'userEmail',
  response.email
);

localStorage.setItem(
  'email',
  response.email
);

localStorage.setItem(
  'userId',
  response.userId
);

localStorage.setItem(
  'userRole',
  response.role
);

localStorage.setItem(
  'userStatus',
  response.status
);
        console.log(
          'Stored Name:',
          response.name
        );console.log(
  'FULL RESPONSE =',
  JSON.stringify(response)
);

        // LOGIN ONLY AFTER OTP VERIFICATION

        const role = response.role;

if (role === 'ADMIN') {

  // Admin Portal
  window.location.href = 'http://localhost:4302';

}
else if (role === 'TRAINER') {

  // Trainer Portal
  window.location.href = 'http://localhost:4201';

}
else {

  // User Dashboard
  this.authService.login();

}

        this.errorMessage = '';

      },

      error: (error) => {

        console.log(error);

        this.errorMessage =
          'Invalid OTP';

      }

    });

  }
startOtpTimer() {

  this.remainingTime = 180;
  this.otpExpired = false;

  if (this.timer) {
    clearInterval(this.timer);
  }

  this.timer = setInterval(() => {

    if (this.remainingTime > 0) {
      this.remainingTime--;
    } else {
      this.remainingTime = 0;
      this.otpExpired = true;
      clearInterval(this.timer);
    }

  }, 1000);

}

get formattedTime(): string {

  const minutes = Math.floor(this.remainingTime / 60);
  const seconds = this.remainingTime % 60;

  return `${minutes.toString().padStart(2, '0')}:${seconds
    .toString()
    .padStart(2, '0')}`;

}
resendOtp() {

  this.otpCode = '';
  this.errorMessage = '';
  this.otpExpired = false;
  this.remainingTime = 180;

  if (this.timer) {
    clearInterval(this.timer);
  }

  this.sendOtp();

}
}