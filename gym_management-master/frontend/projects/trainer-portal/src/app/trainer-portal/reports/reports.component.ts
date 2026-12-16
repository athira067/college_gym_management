import { Component, OnInit } from '@angular/core';
import { ReportsService, ReportItem, ReportStats } from './reports.service';

@Component({
  selector: 'app-reports',
  templateUrl: './reports.component.html',
  styleUrls: []
})
export class ReportsComponent implements OnInit {
  // Data lists
  reports: ReportItem[] = [];
  filteredReports: ReportItem[] = [];
  stats: ReportStats = {
    totalMembers: 0,
    activeSubscriptions: 0,
    expiredSubscriptions: 0,
    monthlyRevenue: 0
  };

  // State variables
  isLoading = true;
  hasError = false;
  
  // Filter variables
  searchQuery = '';
  selectedRole = 'All';
  selectedStatus = 'All';
  startDateInput = '';
  endDateInput = '';

  // Pagination variables
  currentPage = 1;
  pageSize = 5;
  pageSizeOptions = [5, 10, 20, 50];

  // Sorting variables
  sortColumn: keyof ReportItem = 'memberName';
  sortDirection: 'asc' | 'desc' = 'asc';

  // Dropdown options
  roles = ['All', 'Student', 'Staff'];
  statuses = ['All', 'Paid', 'Pending', 'Expired'];

  constructor(private reportsService: ReportsService) {}

  ngOnInit(): void {
    this.loadData();
  }

  loadData(): void {
    this.isLoading = true;
    this.hasError = false;

    // Load statistics
    this.reportsService.getStats().subscribe({
      next: (stats) => {
        this.stats = stats;
      },
      error: (err) => {
        console.error('Error fetching report statistics:', err);
      }
    });

    // Load table data
    this.reportsService.getReports().subscribe({

  next: (data) => {

    console.log('Reports API Response');
    console.log(data);

    this.reports = data;
this.reports = data.map(item => ({

  ...item,

  paymentStatus:
    item.amountPaid > 0
      ? 'Paid'
      : 'Pending'

}));
    this.applyFilters();

    setTimeout(() => {
      this.isLoading = false;
    }, 600);

  },

  error: (err) => {

    console.error(
      'Error fetching report members list:',
      err
    );

    this.isLoading = false;

    this.hasError = true;

  }

});
  }

  // Filter logic
  applyFilters(): void {
    let result = [...this.reports];

    // 1. Text Search (ID, Name, Registration ID)
    if (this.searchQuery.trim()) {
      const query = this.searchQuery.toLowerCase().trim();
      result = result.filter(item => 
        item.memberName.toLowerCase().includes(query) ||
        item.memberId.toLowerCase().includes(query) ||
        (item.registrationId && item.registrationId.toLowerCase().includes(query))
      );
    }

    // 2. Membership Role filter
    if (this.selectedRole !== 'All') {
      result = result.filter(item => item.role === this.selectedRole);
    }

    // 3. Status filter
    if (this.selectedStatus !== 'All') {
      result = result.filter(item => item.paymentStatus === this.selectedStatus);
    }

    // 4. Date range filter
    if (this.startDateInput) {
      const startFilter = new Date(this.startDateInput);
      result = result.filter(item => {
        const itemDate = new Date(item.startDate);
        return itemDate >= startFilter;
      });
    }

    if (this.endDateInput) {
      const endFilter = new Date(this.endDateInput);
      // set to end of the day
      endFilter.setHours(23, 59, 59, 999);
      result = result.filter(item => {
        const itemDate = new Date(item.endDate);
        return itemDate <= endFilter;
      });
    }

    // Apply Sorting
    this.sortData(result);

    this.filteredReports = result;
    this.currentPage = 1; // Reset to page 1 on filter changes
  }

  clearFilters(): void {
    this.searchQuery = '';
    this.selectedRole = 'All';
    this.selectedStatus = 'All';
    this.startDateInput = '';
    this.endDateInput = '';
    this.applyFilters();
  }

  // Sorting logic
  toggleSort(column: keyof ReportItem): void {
    if (this.sortColumn === column) {
      this.sortDirection = this.sortDirection === 'asc' ? 'desc' : 'asc';
    } else {
      this.sortColumn = column;
      this.sortDirection = 'asc';
    }
    this.applyFilters();
  }

  private sortData(data: ReportItem[]): void {
    data.sort((a, b) => {
      let valA = a[this.sortColumn] ?? '';
      let valB = b[this.sortColumn] ?? '';

      // Handle numbers
      if (typeof valA === 'number' && typeof valB === 'number') {
        return this.sortDirection === 'asc' ? valA - valB : valB - valA;
      }

      // Handle dates
      if (this.sortColumn === 'startDate' || this.sortColumn === 'endDate') {
        const dateA = new Date(valA as string).getTime();
        const dateB = new Date(valB as string).getTime();
        return this.sortDirection === 'asc' ? dateA - dateB : dateB - dateA;
      }

      // Default string comparison
      const strA = String(valA).toLowerCase();
      const strB = String(valB).toLowerCase();
      if (strA < strB) return this.sortDirection === 'asc' ? -1 : 1;
      if (strA > strB) return this.sortDirection === 'asc' ? 1 : -1;
      return 0;
    });
  }

  // Pagination getters
  get totalItems(): number {
    return this.filteredReports.length;
  }

  get totalPages(): number {
    return Math.ceil(this.totalItems / this.pageSize);
  }

  get paginatedReports(): ReportItem[] {
    const startIndex = (this.currentPage - 1) * this.pageSize;
    return this.filteredReports.slice(startIndex, startIndex + this.pageSize);
  }

  get startIndexLabel(): number {
    if (this.totalItems === 0) return 0;
    return (this.currentPage - 1) * this.pageSize + 1;
  }

  get endIndexLabel(): number {
    return Math.min(this.currentPage * this.pageSize, this.totalItems);
  }

  get pageNumbers(): number[] {
    const pages: number[] = [];
    for (let i = 1; i <= this.totalPages; i++) {
      pages.push(i);
    }
    return pages;
  }

  goToPage(page: number): void {
    if (page >= 1 && page <= this.totalPages) {
      this.currentPage = page;
    }
  }

  onPageSizeChange(event: Event): void {
    const select = event.target as HTMLSelectElement;
    this.pageSize = parseInt(select.value, 10);
    this.currentPage = 1;
  }

  // Export functions
  exportToCSV(): void {
    if (this.filteredReports.length === 0) {
      alert('No data available to export.');
      return;
    }

    const headers = ['Member ID', 'Member Name', 'Registration ID', 'Role', 'Plan Name', 'Service Type', 'Start Date', 'End Date', 'Visits', 'Payment Status', 'Amount Paid'];
    const rows = this.filteredReports.map(item => [
      item.memberId,
      `"${item.memberName.replace(/"/g, '""')}"`,
      item.registrationId || '',
      item.role,
      item.planName,
      `"${item.serviceType}"`,
      item.startDate,
      item.endDate,
      item.totalVisits,
      item.paymentStatus,
      item.amountPaid
    ]);

    const csvContent = 'data:text/csv;charset=utf-8,' 
      + [headers.join(','), ...rows.map(e => e.join(','))].join('\n');
    
    const encodedUri = encodeURI(csvContent);
    const link = document.createElement('a');
    link.setAttribute('href', encodedUri);
    link.setAttribute('download', `Member_Reports_${new Date().toISOString().split('T')[0]}.csv`);
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
  }

  exportToPDF(): void {
    window.print();
  }

  // Action methods
  openActionsMenu(item: ReportItem): void {
    alert(`Actions for ${item.memberName} (${item.memberId}):\nView Profile, Edit Subscription, or Record Visit.`);
  }

  // State test triggers (only for demonstration/easy debugging)
  triggerErrorState(): void {
    this.hasError = true;
    this.isLoading = false;
  }
}
