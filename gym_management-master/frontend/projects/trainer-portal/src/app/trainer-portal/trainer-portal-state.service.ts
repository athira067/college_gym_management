import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class TrainerPortalStateService {

  private sidebarTitle = '';

  setSidebarTitle(title: string): void {
    this.sidebarTitle = title;
  }

  getSidebarTitle(): string {
    return this.sidebarTitle;
  }
}