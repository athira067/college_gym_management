import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';

@Injectable({
  providedIn: 'root'
})
export class SubscriptionService {

  constructor(
    private http: HttpClient
  ) {}

  getSubscription(userId: string) {

    return this.http.get<any>(
      `http://localhost:8080/user/subscription/${userId}`
    );

  }
}