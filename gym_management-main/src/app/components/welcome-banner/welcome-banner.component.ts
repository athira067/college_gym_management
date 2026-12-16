import { Component, OnInit } from '@angular/core';

@Component({
  selector: 'app-welcome-banner',
  templateUrl: './welcome-banner.component.html',
  styleUrls: ['./welcome-banner.component.css']
})
export class WelcomeBannerComponent implements OnInit {

  userName: string = '';
  userStatus: string = '';

  ngOnInit(): void {

    this.userName = localStorage.getItem('userName') || '';
    this.userStatus = localStorage.getItem('userStatus') || '';

    console.log(
      'Logged In User:',
      this.userName
    );

  }

}