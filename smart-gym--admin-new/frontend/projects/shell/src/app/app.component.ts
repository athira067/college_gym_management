import { Component } from '@angular/core';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent {
  logout(): void {
    localStorage.clear();
    sessionStorage.clear();

    window.location.href = 'http://localhost:4200';
  }
  title = 'shell';
}
