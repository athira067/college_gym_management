import { Component, OnInit, OnDestroy } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Subscription } from 'rxjs';

import { io } from 'socket.io-client';

interface SessionLogEntry {
  userId: string;
  name: string;
  checkInTime: string;
  checkOutTime: string;
  timestamp: Date;
}

@Component({
  selector: 'app-check-in-out',
  templateUrl: './check-in-out.component.html',
  
})
export class CheckInOutComponent implements OnInit, OnDestroy {
  currentState: 'READY' | 'CHECKED_IN' | 'CHECKED_OUT' = 'READY';
  cardStatus: { [uid: string]: 'in' | 'out' } = {};
  sessionLogs: SessionLogEntry[] = [];
  
  activeMember: any = null;
  activeTime: string = '';
  errorMessage: string = '';
  
  socketConnected: boolean = false;
  private socket: any = null;
  private autoResetTimeout: any = null;
  private backendUrl = 'http://localhost:8080';
  private socketUrl = 'http://localhost:5000';

  constructor(private http: HttpClient) {}

ngOnInit(): void {
  this.currentState = 'READY';
  this.errorMessage = '';

  this.startRfidReader();
  this.connectSocket();
  // this.loadRecentTaps();
}

  ngOnDestroy(): void {
    if (this.socket) {
      this.socket.disconnect();
    }
    if (this.autoResetTimeout) {
      clearTimeout(this.autoResetTimeout);
    }
  }

  private startRfidReader(): void {
    this.http.post(`${this.socketUrl}/api/read/start`, {}).subscribe({
      next: () => console.log('RFID hardware scanner initiated successfully.'),
      error: (err) => console.warn('Could not start RFID hardware scanner via API:', err)
    });
  }

  private connectSocket(): void {
    try {
      this.socket = io(this.socketUrl, {
        transports: ['websocket', 'polling'],
        reconnection: true,
        reconnectionAttempts: 10,
        reconnectionDelay: 1000
      });

      this.socket.on('connect', () => {
        this.socketConnected = true;
        console.log('Connected to RFID hardware socket server.');
      });

      this.socket.on('disconnect', () => {
        this.socketConnected = false;
        console.log('Disconnected from RFID hardware socket server.');
      });

      this.socket.on('connect_error', () => {
        this.socketConnected = false;
      });

      this.socket.on('rfid_data', (payload: any) => {
        const uid = (payload.data || '').trim().toUpperCase();
        if (uid) {
          this.handleCardTap(uid);
        }
      });
    } catch (err) {
      console.error('Socket.io client initialization failed:', err);
    }
  }

  handleCardTap(uid: string): void {

  if (this.autoResetTimeout) {
    clearTimeout(this.autoResetTimeout);
  }

  console.log('UID =', uid);
  console.log('CARD STATUS OBJECT =', this.cardStatus);

  const prevStatus = this.cardStatus[uid];

  console.log('PREVIOUS STATUS =', prevStatus);

  const targetAction =
    prevStatus === 'in'
      ? 'OUT'
      : 'IN';

  console.log('TARGET ACTION =', targetAction);

  this.performCheckInOut(uid, targetAction);
}

  private performCheckInOut(uid: string, action: 'IN' | 'OUT'): void {
   const url =
  action === 'IN'
    ? `${this.backendUrl}/attendance/checkin`
    : `${this.backendUrl}/attendance/checkout`;
console.log('ACTION =', action);
console.log('URL =', url);

this.http.post<any>(url, {
  userId: uid
}).subscribe({
  
      next: (res) => {
console.log("SUCCESS =", res.success);
console.log("RESPONSE =", res);
  if (res.success) {
          console.log('API RESPONSE:', res);
          const record = res;
          this.activeMember = {
  memberId: record.userId,
  name: record.name,
  role: 'Student',
  registrationId: record.userId
};

         this.activeTime = this.formatTime(new Date());

if (action === 'IN') {
this.errorMessage = '';
  console.log('CHECK IN SUCCESS');

  this.currentState = 'CHECKED_IN';
  this.cardStatus[uid] = 'in';

  this.addCheckInLog(
    res.userId,
    res.name
  );

  console.log('SESSION LOGS AFTER IN = ', this.sessionLogs);

} else {

  console.log('CHECK OUT SUCCESS');
 this.errorMessage = '';
  this.currentState = 'CHECKED_OUT';
  this.cardStatus[uid] = 'out';

  this.addCheckOutLog(
    res.userId,
    res.name
  );

  console.log('SESSION LOGS AFTER OUT = ', this.sessionLogs);
}
          

          // Auto reset to READY state after 5 seconds
          this.scheduleAutoReset();
    } else {

  console.log('ACCESS DENIED');

  console.log(
    'FULL RESPONSE = ',
    JSON.stringify(res)
  );

  console.log(
    'MESSAGE FROM BACKEND = ',
    res.message
  );

  this.showError(
    res.message || 'Access Denied'
  );
}
      },
   error: (err) => {

  console.error(
    'API Error during check-in/out:',
    err
  );

  console.log(
    'ERROR BODY = ',
    err.error
  );

  console.log(
    'ERROR MESSAGE = ',
    err.error?.message
  );

  this.showError(
    err.error?.message ||
    'ACCESS DENIED'
  );

}
    });
  }

  loadRecentTaps(): void {
    this.http.get<any[]>(`${this.backendUrl}/recent-taps`).subscribe({
      next: (data) => {
        this.sessionLogs = data || [];
      },
      error: (err) => console.error('Failed to load recent taps:', err)
    });
  }

 private addCheckInLog(userId: string, name: string): void {

  console.log('ADD CHECKIN LOG CALLED');

  const timeStr = this.formatTime(new Date());

  const existing = this.sessionLogs.find(
    log => log.userId === userId && log.checkOutTime === '—'
  );

  if (!existing) {

    this.sessionLogs.unshift({
      userId,
      name,
      checkInTime: timeStr,
      checkOutTime: '—',
      timestamp: new Date()
    });

    console.log('SESSION LOGS = ', this.sessionLogs);

    if (this.sessionLogs.length > 10) {
      this.sessionLogs.pop();
    }
  }
}

  private addCheckOutLog(userId: string, name: string): void {
    const timeStr = this.formatTime(new Date());
    // Find the most recent active session for this user
    const existing = this.sessionLogs.find(log => log.userId === userId && log.checkOutTime === '—');
    if (existing) {
      existing.checkOutTime = timeStr;
    } else {
      // If none found (e.g. checked in before page loaded), add new row with missing check-in
      this.sessionLogs.unshift({
        userId,
        name,
        checkInTime: '—',
        checkOutTime: timeStr,
        timestamp: new Date()
      });
      if (this.sessionLogs.length > 10) {
        this.sessionLogs.pop();
      }
    }
  }

  private scheduleAutoReset(): void {
    this.autoResetTimeout = setTimeout(() => {
      this.currentState = 'READY';
      this.activeMember = null;
       this.errorMessage = ''; 
      this.activeTime = '';
    }, 5000);
  }

 private showError(msg: string): void {

  this.errorMessage = msg;

  

  this.currentState = 'READY';

  this.activeMember = null;

  this.activeTime = '';

  this.scheduleAutoReset();
}

  formatTime(date: Date): string {
    const hh = String(date.getHours()).padStart(2, '0');
    const mm = String(date.getMinutes()).padStart(2, '0');
    return `${hh}:${mm}`;
  }

  // Debug methods for manual UI testing
  simulateTap(uid: string): void {
    this.handleCardTap(uid);
  }
}
