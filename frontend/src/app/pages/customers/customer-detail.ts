import { Component, effect, inject, input, numberAttribute, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { CustomerApi } from '../../core/customer-api';
import { Customer, Rental } from '../../core/models';
import { Notifier } from '../../core/notifier';
import { RentalApi } from '../../core/rental-api';
import { RentalTable } from '../../shared/rental-table';

/** F1 - details of a customer, with the rentals history (F3). */
@Component({
  selector: 'app-customer-detail',
  imports: [RouterLink, RentalTable],
  template: `
    @if (customer(); as customer) {
      <div class="page-header">
        <div>
          <a routerLink="/customers" class="small">← Customers</a>
          <h1>{{ customer.firstName }} {{ customer.lastName }}</h1>
          <p>Customer #{{ customer.id }}</p>
        </div>
        <a class="btn" routerLink="/rentals/new" [queryParams]="{ customerId: customer.id }">
          New rental
        </a>
      </div>

      <div class="stack">
        <div class="grid-2">
          <section class="card">
            <h2 class="card-header">Contact</h2>
            <dl class="details">
              <dt>Email</dt>
              <dd>{{ customer.email }}</dd>
              <dt>Phone</dt>
              <dd class="mono">{{ customer.phone }}</dd>
              <dt>Birth date</dt>
              <dd class="mono">{{ customer.birthDate }}</dd>
            </dl>
          </section>
          <section class="card">
            <h2 class="card-header">Driving license</h2>
            <dl class="details">
              <dt>Number</dt>
              <dd class="mono">{{ customer.drivingLicense.licenseNumber }}</dd>
              <dt>Issued</dt>
              <dd class="mono">{{ customer.drivingLicense.issueDate }}</dd>
              <dt>Expires</dt>
              <dd class="mono">{{ customer.drivingLicense.expiryDate }}</dd>
            </dl>
          </section>
        </div>

        <section class="card flush">
          <div class="card-header"><h2>Rentals</h2></div>
          <app-rental-table
            [rentals]="rentals()"
            [showCustomer]="false"
            emptyText="This customer has no rentals yet."
          />
        </section>
      </div>
    } @else {
      <div class="empty">Loading…</div>
    }
  `,
})
export class CustomerDetail {
  private readonly customerApi = inject(CustomerApi);
  private readonly rentalApi = inject(RentalApi);
  private readonly notifier = inject(Notifier);

  readonly id = input.required({ transform: numberAttribute });

  protected readonly customer = signal<Customer | null>(null);
  protected readonly rentals = signal<Rental[]>([]);

  constructor() {
    effect(() => this.load(this.id()));
  }

  private load(id: number): void {
    forkJoin({
      customer: this.customerApi.get(id),
      rentals: this.rentalApi.getForCustomer(id),
    }).subscribe({
      next: ({ customer, rentals }) => {
        this.customer.set(customer);
        this.rentals.set(rentals);
      },
      error: (error) => this.notifier.error(error),
    });
  }
}
