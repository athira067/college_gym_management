import { Component, OnInit } from '@angular/core';

@Component({
  selector: 'app-welcome-banner',
  templateUrl: './welcome-banner.component.html',
  styleUrls: ['./welcome-banner.component.css']
})
export class WelcomeBannerComponent implements OnInit {

  userName: string = '';

  ngOnInit(): void {

    this.userName =
      localStorage.getItem('userName') || '';

    console.log(
      'Logged In User:',
      this.userName
    );

  }

}