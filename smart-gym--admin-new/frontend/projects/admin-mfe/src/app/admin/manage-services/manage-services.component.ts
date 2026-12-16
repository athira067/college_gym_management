import { Component, OnInit } from '@angular/core';
import { GymService, ServicePlan } from '../../services/gym.service';

@Component({
  selector: 'app-manage-services',
  templateUrl: './manage-services.component.html',
  styleUrls: ['./manage-services.component.css']
})
export class ManageServicesComponent implements OnInit {
  services: ServicePlan[] = [];
  loading = true;

  // Modal & Form State
  showModal = false;
  editingId: string | null = null;

  serviceName = '';
  category = 'Add-On';
  studentPrice: number | null = null;
  staffPrice: number | null = null;
registrationFee: number | null = null;
  constructor(private gymService: GymService) {}

 ngOnInit(): void {
  this.gymService.getServices().subscribe({
    next: (data: ServicePlan[]) => {
      this.services = data;
      this.loading = false;
    },
    error: (err) => {
      console.error('Failed to load services', err);
      this.loading = false;
    }
  });
}

  openNewServiceModal(): void {
    this.editingId = null;
    this.serviceName = '';
    this.category = 'Add-On';
    this.registrationFee = null;
    this.studentPrice = null;
    this.staffPrice = null;
    this.showModal = true;
  }            

  openEditServiceModal(service: ServicePlan): void {
    this.editingId = service.id || null;
    this.serviceName = service.serviceName;
    this.category = service.category;
    this.registrationFee = service.registrationFee;
    this.studentPrice = service.studentPrice;
    this.staffPrice = service.staffPrice;
    this.showModal = true;
  }

  closeModal(): void {
    this.showModal = false;
    this.editingId = null;
  }

  saveService(): void {
    if (!this.serviceName.trim()) {
      alert('Please enter a service name.');
      return;
    }
    if (this.studentPrice === null || this.studentPrice < 0) {
      alert('Please enter a valid student price.');
      return;
    }
    if (this.staffPrice === null || this.staffPrice < 0) {
      alert('Please enter a valid staff price.');
      return;
    }

   const serviceData: Omit<ServicePlan, 'id'> = {

  serviceName: this.serviceName,

  category: this.category,

  registrationFee: this.registrationFee || 0,

  studentPrice: this.studentPrice || 0,

  staffPrice: this.staffPrice || 0,

  status: 'Active'

};
    if (this.editingId) {
      // Edit mode
      this.gymService.updateService(this.editingId, serviceData).subscribe(() => {
        this.closeModal();
      });
    } else {
      // Create mode
      this.gymService.addService(serviceData).subscribe(() => {
        this.closeModal();
      });
    }
  }

  deleteService(id: string | undefined): void {
    if (!id) return;
    if (confirm('Are you sure you want to delete this service?')) {
      this.gymService.deleteService(id).subscribe({
        error: (err) => console.error('Failed to delete service', err)
      });
    }
  }
}
