import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';

@Component({
  selector: 'app-member-portal-placeholder',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="min-h-screen flex items-center justify-center bg-gymDark-bg px-4 relative overflow-hidden text-center">
      <div class="absolute top-1/4 left-1/4 w-72 h-72 bg-blue-500 opacity-10 rounded-full blur-3xl"></div>
      <div class="max-w-md bg-gymDark-card border border-gymDark-border rounded-2xl p-8 shadow-2xl relative z-10">
        <div class="w-12 h-12 rounded-xl bg-gymAccent-blue/20 text-gymAccent-blue flex items-center justify-center mx-auto mb-4">
          <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
            <path stroke-linecap="round" stroke-linejoin="round" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
          </svg>
        </div>
        <h2 class="text-2xl font-bold text-white mb-2">Member Portal</h2>
        <p class="text-gymDark-textMuted mb-6">Welcome! The Gym Member Portal is currently under construction. Please contact your trainer to view your records.</p>
        <button 
          (click)="logout()" 
          class="px-5 py-2.5 bg-gymDark-input border border-gymDark-border hover:bg-gymDark-border text-white text-sm font-semibold rounded-xl transition-all"
        >
          Return to Login
        </button>
      </div>
    </div>
  `
})
export class MemberPortalPlaceholderComponent {
  constructor(private router: Router) {}
  logout() {
    localStorage.clear();
    this.router.navigate(['/login']);
  }
}
