import { Component } from '@angular/core';
import {
  ChartConfiguration,
  ChartType
} from 'chart.js';
import { OnInit } from '@angular/core';
import { WeeklyChartService } from './weekly-chart.service';

@Component({
  selector: 'app-weekly-chart',
  templateUrl: './weekly-chart.component.html',
  styleUrls: ['./weekly-chart.component.css']
})
export class WeeklyChartComponent implements OnInit {
constructor(
  private weeklyChartService: WeeklyChartService
) {}
  public barChartType: 'bar' = 'bar';

  public barChartData: ChartConfiguration<'bar'>['data'] = {
    labels: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'],
    datasets: [
  {
    data: [0,0,0,0,0,0,0],
   label: 'Minutes Spent',
    backgroundColor: '#9BE31C',
    borderRadius: 12,
    borderSkipped: false,
    barThickness: 26,
    hoverBackgroundColor: '#B6FF3B'
  }
]
  };

  public barChartOptions: ChartConfiguration<'bar'>['options'] = {

    responsive: true,
    maintainAspectRatio: false,

    plugins: {
      legend: {
        display: false
      }
    },

    scales: {

      x: {
        ticks: {
          color: '#7E8797'
        },
        grid: {
          display: false
        }
      },

      y: {
  min: 0,
  max: 60,

  ticks: {

    color: '#7E8797',

    stepSize: 15,

    callback: function(value: any) {

      switch (value) {

        case 0:
          return '0';

        case 15:
          return '15 min';

        case 30:
          return '30 min';

        case 45:
          return '45 min';

        case 60:
          return '1 hr';

        default:
          return '';
      }

    }

  },

  grid: {
    color: '#1E293B'
  },

  border: {
    display: false
  }

}

    }

  };

  ngOnInit(): void {
    const userId = localStorage.getItem('userId');
    if (userId) {
      this.weeklyChartService.getWeeklyAttendance(userId).subscribe(data => {
        this.barChartData.datasets[0].data = [
          data.monday,
          data.tuesday,
          data.wednesday,
          data.thursday,
          data.friday,
          data.saturday,
          data.sunday
        ];
      });
    }
  }
}