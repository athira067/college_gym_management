import { Component } from '@angular/core';
import {
  ChartConfiguration,
  ChartType
} from 'chart.js';

@Component({
  selector: 'app-weekly-chart',
  templateUrl: './weekly-chart.component.html',
  styleUrls: ['./weekly-chart.component.css']
})
export class WeeklyChartComponent {

  public barChartType: 'bar' = 'bar';

  public barChartData: ChartConfiguration<'bar'>['data'] = {
    labels: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'],
    datasets: [
      {
        data: [4, 6, 3, 8, 5, 7, 4],
        label: 'Attendance',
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
        ticks: {
          color: '#7E8797'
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

}