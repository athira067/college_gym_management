import { Component } from '@angular/core';
import { NavigationService } from '../../services/navigation.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-sidebar',
  templateUrl: './sidebar.component.html',
  styleUrls: ['./sidebar.component.css']
})
export class SidebarComponent {
  constructor(
    public navService: NavigationService,
    private authService: AuthService
  ) {}

  selectTab(tab: string) {
    this.navService.setTab(tab);
  }

  logout() {
    this.authService.logout();
  }
}
