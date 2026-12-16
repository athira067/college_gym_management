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
  
   getPreviousPlans(userId: string) {

    return this.http.get<any[]>(
      `http://localhost:8080/subscription/history/${userId}`
    );

  }
getReviewDetails(data: any) {

  return this.http.post(

    'http://localhost:8080/subscription/review',

    data

  );

}
getRenewalDetails(userId: string) {

  return this.http.get<any>(
    `http://localhost:8080/subscription/renewal/${userId}`
  );

}
}