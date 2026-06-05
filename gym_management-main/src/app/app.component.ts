import { Component } from '@angular/core';
import { NavigationService } from './services/navigation.service';
import { AuthService } from './services/auth.service';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent {
  title = 'antigravity-workspace';

  constructor(
    public navService: NavigationService,
    public authService: AuthService
  ) {}
}
