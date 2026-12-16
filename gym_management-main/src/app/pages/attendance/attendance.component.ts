import { Component, OnInit } from '@angular/core';
import { AttendanceService, AttendanceRecord } from './attendance.service';
import { ChartConfiguration, ChartOptions } from 'chart.js';
import { NavigationService } from '../../services/navigation.service';
import { HttpClient } from '@angular/common/http';
@Component({
  selector: 'app-attendance',
  templateUrl: './attendance.component.html',
  styleUrls: ['./attendance.component.css']
})
export class AttendanceComponent implements OnInit {
  records: AttendanceRecord[] = [];
  totalSessions = 0;
  currentStreak = 0;
  avgDuration = '0h 0m';
  userStatus: string = '';
  userName: string = '';
  subscription: any = null;

  // Chart configuration
  public lineChartData: ChartConfiguration<'line'>['data'] = {
    labels: [],
    datasets: [
      {
        data: [],
        label: 'Workout duration',
        fill: true,
        tension: 0.4,
        borderColor: '#9BE31C',
        backgroundColor: 'rgba(155, 227, 28, 0.1)',
        pointBackgroundColor: '#9BE31C',
        pointBorderColor: '#fff',
        pointHoverBackgroundColor: '#fff',
        pointHoverBorderColor: '#9BE31C'
      }
    ]
  };

  public lineChartOptions: ChartOptions<'line'> = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: { display: false }
    },
    scales: {
      x: { grid: { color: 'rgba(255,255,255,0.05)' }, ticks: { color: '#9CA3AF', font: { size: 10 } } },
      y: { grid: { color: 'rgba(255,255,255,0.05)' }, ticks: { color: '#9CA3AF', font: { size: 10 } }, beginAtZero: true }
    }
  };

  constructor(
    private attendanceService: AttendanceService,
    private navService: NavigationService,
    private http: HttpClient
  ) {}
  

  goBack() {
    this.navService.setTab('dashboard');
  }

  goToSubscribe() {
    this.navService.setTab('subscription');
  }

  ngOnInit(): void {

  const userId = localStorage.getItem('userId') || '';
  const email =
  localStorage.getItem('userEmail') || '';

  this.userName =
    localStorage.getItem('userName') || 'CHAMP';

  fetch(`http://localhost:8080/user/dashboard/${email}`)
    .then(response => response.json())
    .then(user => {

      this.userStatus = user.status;

      localStorage.setItem(
        'userStatus',
        user.status
      );

      if (this.userStatus === 'ACTIVE') {

        this.attendanceService
          .getUserAttendance(userId)
          .subscribe({

            next: (data: AttendanceRecord[]) => {
              console.log("RECORDS =", data);

              console.log(
                'Attendance API Response:',
                data
              );

              this.records = data || [];

              this.calculateStats();

              this.prepareChartData();

            },

            error: (err: unknown) => {

              console.error(
                'Attendance API Error:',
                err
              );

            }

          });

      }

    });
}

  calculateStats() {
    this.totalSessions = this.records.length;
    let totalMins = 0;
    this.records.forEach(r => {
      if (r.durationMinutes) totalMins += r.durationMinutes;
    });
    if (this.totalSessions > 0) {
      const avgMins = Math.round(totalMins / this.totalSessions);
      const h = Math.floor(avgMins / 60);
      const m = avgMins % 60;
      this.avgDuration = h > 0 ? `${h}h ${m}m` : `${m}m`;
    }
    this.currentStreak = this.totalSessions > 0 ? 12 : 0;
  }

    prepareChartData() {
    const labels: string[] = [];
    const dataPoints: number[] = [];
    const today = new Date();

    for (let i = 13; i >= 0; i--) {
      const d = new Date(today);
      d.setDate(d.getDate() - i);
      const dateStr = d.toISOString().split('T')[0];

      labels.push(('0' + d.getDate()).slice(-2));

      const record = this.records.find(
        r =>
          r.checkInTime &&
          r.checkInTime.startsWith(dateStr)
      );

      dataPoints.push(record?.durationMinutes || 0);
    }

    this.lineChartData = {
      labels: labels,
      datasets: [
        {
          data: dataPoints,
          label: 'Workout duration',
          fill: true,
          tension: 0.4,
          borderColor: '#9BE31C',
          backgroundColor: 'rgba(155, 227, 28, 0.1)',
        }
      ]
    };
  }

  formatDuration(minutes: number): string {

    if (!minutes || minutes <= 0) {
      return '0m';
    }

    if (minutes < 60) {
      return `${minutes}m`;
    }

    const hours = Math.floor(minutes / 60);
    const mins = minutes % 60;

    if (mins === 0) {
      return `${hours}h`;
    }

    return `${hours}h ${mins}m`;
  }

}
  

