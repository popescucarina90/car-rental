import { Component, inject, input } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { Rental } from '../core/models';
import { displayStatus } from '../core/rental-rules';
import { LeiPipe } from './lei.pipe';
import { StatusBadge } from './status-badge';

/** Table of rentals used on the overview, rentals and customer pages. A row opens the rental. */
@Component({
  selector: 'app-rental-table',
  imports: [RouterLink, StatusBadge, LeiPipe],
  template: `
    @if (rentals().length) {
      <div class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>#</th>
              @if (showCustomer()) {
                <th>Customer</th>
              }
              <th>Car</th>
              <th>Period</th>
              <th>Pickup → return</th>
              <th>Status</th>
              <th class="num">Total</th>
            </tr>
          </thead>
          <tbody>
            @for (rental of rentals(); track rental.id) {
              <tr class="clickable" (click)="open(rental)">
                <td>
                  <a [routerLink]="['/rentals', rental.id]">#{{ rental.id }}</a>
                </td>
                @if (showCustomer()) {
                  <td>{{ rental.customerName }}</td>
                }
                <td class="mono">{{ rental.carPlateNumber }}</td>
                <td class="mono">{{ rental.startDate }} → {{ rental.endDate }}</td>
                <td>{{ rental.pickupBranch }} → {{ rental.returnBranch }}</td>
                <td><app-status-badge [status]="displayStatus(rental)" /></td>
                <td class="num">{{ rental.totalPrice | lei }}</td>
              </tr>
            }
          </tbody>
        </table>
      </div>
    } @else {
      <div class="empty">{{ emptyText() }}</div>
    }
  `,
})
export class RentalTable {
  private readonly router = inject(Router);

  readonly rentals = input.required<Rental[]>();
  readonly showCustomer = input(true);
  readonly emptyText = input('No rentals.');

  protected readonly displayStatus = displayStatus;

  protected open(rental: Rental): void {
    this.router.navigate(['/rentals', rental.id]);
  }
}
