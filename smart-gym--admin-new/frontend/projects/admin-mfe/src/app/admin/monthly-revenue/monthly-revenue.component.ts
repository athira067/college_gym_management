import { Component, OnInit } from '@angular/core';
import { GymService, RevenueRecord } from '../../services/gym.service';

@Component({
  selector: 'app-monthly-revenue',
  templateUrl: './monthly-revenue.component.html',
  styleUrls: ['./monthly-revenue.component.css']
})
export class MonthlyRevenueComponent implements OnInit {
  records: RevenueRecord[] = [];
  loading = true;

  // Search & Filter State
  searchQuery = '';
  showFilterModal = false;

  // Filter Values
  roleFilter = 'All';
  paymentTypeFilter = 'All';
  planFilter = 'All';

  constructor(private gymService: GymService) {}

  ngOnInit(): void {
    this.gymService.getRevenueRecords().subscribe({
      next: (data) => {
        this.records = data;
        this.loading = false;
      },
      error: (err) => {
        console.error('Failed to load revenue records', err);
        this.loading = false;
      }
    });
  }

  get filteredRecords(): RevenueRecord[] {
    return this.records.filter(r => {
      // 1. Search Query filter (checks name, ID, role, service name, payment type)
      const q = this.searchQuery.toLowerCase().trim();
      const matchesSearch = !q || 
        r.userName.toLowerCase().includes(q) ||
        r.userId.toLowerCase().includes(q) ||
        r.role.toLowerCase().includes(q) ||
        r.serviceName.toLowerCase().includes(q) ||
        r.paymentType.toLowerCase().includes(q) ||
        r.paymentDate.toLowerCase().includes(q) ||
        r.amount.toString().includes(q);

      // 2. Role filter
      const matchesRole = this.roleFilter === 'All' || r.role === this.roleFilter;

      // 3. Payment Type filter
      const matchesPaymentType = this.paymentTypeFilter === 'All' || r.paymentType === this.paymentTypeFilter;

      // 4. Plan filter
      const matchesPlan = this.planFilter === 'All' || r.serviceName === this.planFilter;

      return matchesSearch && matchesRole && matchesPaymentType && matchesPlan;
    });
  }

  toggleFilterModal(): void {
    this.showFilterModal = !this.showFilterModal;
  }

  resetFilters(): void {
    this.roleFilter = 'All';
    this.paymentTypeFilter = 'All';
    this.planFilter = 'All';
    this.searchQuery = '';
  }

  exportCsv(): void {
    const list = this.filteredRecords;
    if (list.length === 0) {
      alert('No data available to export.');
      return;
    }

    const headers = ['User Name', 'User ID', 'Role', 'Services & Plan', 'Payment Type', 'Payment Date', 'Payment Status', 'Amount'];
    const csvContent = [
      headers.join(','),
      ...list.map(r => [
        `"${r.userName.replace(/"/g, '""')}"`,
        `"${r.userId.replace(/"/g, '""')}"`,
        `"${r.role}"`,
        `"${r.serviceName.replace(/"/g, '""')}"`,
        `"${r.paymentType}"`,
        `"${r.paymentDate}"`,
        `"${r.paymentStatus}"`,
        r.amount
      ].join(','))
    ].join('\n');

    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.setAttribute('href', url);
    link.setAttribute('download', 'gym_monthly_revenue.csv');
    link.style.visibility = 'hidden';
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
  }
}
