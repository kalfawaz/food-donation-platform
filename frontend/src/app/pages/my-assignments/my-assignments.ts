import { Component, inject, OnInit } from '@angular/core';
import { DatePipe } from '@angular/common';
import { AssignmentService } from '../../services/assignment.service';
import { Assignment } from '../../models';

// PB-16 view my deliveries, PB-17 confirm pickup, PB-18 confirm delivery
@Component({
  selector: 'app-my-assignments',
  imports: [DatePipe],
  templateUrl: './my-assignments.html'
})
export class MyAssignments implements OnInit {
  private assignmentService = inject(AssignmentService);

  assignments: Assignment[] = [];
  loaded = false;
  busyId: number | null = null;
  error = '';
  message = '';

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.assignmentService.getMyAssignments().subscribe({
      next: list => { this.assignments = list; this.loaded = true; },
      error: () => this.error = 'Could not load your deliveries'
    });
  }

  // Deliveries still to do come first
  get active(): Assignment[] {
    return this.assignments.filter(a => a.donationStatus === 'ASSIGNED' || a.donationStatus === 'PICKED_UP');
  }

  get finished(): Assignment[] {
    return this.assignments.filter(a => a.donationStatus !== 'ASSIGNED' && a.donationStatus !== 'PICKED_UP');
  }

  pickup(a: Assignment): void {
    this.run(a, this.assignmentService.confirmPickup(a.assignmentId), `Pickup of "${a.foodType}" confirmed. Now deliver it to ${a.charityName}.`);
  }

  deliver(a: Assignment): void {
    this.run(a, this.assignmentService.confirmDelivery(a.assignmentId), `Delivery of "${a.foodType}" confirmed. Thank you!`);
  }

  private run(a: Assignment, call: ReturnType<AssignmentService['confirmPickup']>, success: string): void {
    this.error = '';
    this.message = '';
    this.busyId = a.assignmentId;
    call.subscribe({
      next: () => { this.busyId = null; this.message = success; this.load(); },
      error: err => { this.busyId = null; this.error = err.error?.message ?? 'Could not save'; }
    });
  }
}
