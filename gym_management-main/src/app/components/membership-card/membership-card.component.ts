import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-membership-card',
  templateUrl: './membership-card.component.html',
  styleUrls: ['./membership-card.component.css']
})
export class MembershipCardComponent {

  @Input()
  subscription: any;

}