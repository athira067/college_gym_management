import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class NavigationService {
  private activeTabSubject = new BehaviorSubject<string>('dashboard');
  activeTab$ = this.activeTabSubject.asObservable();

  setTab(tab: string) {
    this.activeTabSubject.next(tab);
  }

  get currentTab(): string {
    return this.activeTabSubject.value;
  }
}
