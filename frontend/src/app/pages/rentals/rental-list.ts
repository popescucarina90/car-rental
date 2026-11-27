import { Component, effect, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { RENTAL_STATUSES, Rental, RentalStatus } from '../../core/models';
import { Notifier } from '../../core/notifier';
import { RentalApi } from '../../core/rental-api';
import { RentalTable } from '../../shared/rental-table';

/** F3 - all the rentals, newest first, filtered by status. */
@Component({
  selector: 'app-rental-list',
  imports: [RouterLink, RentalTable],
  template: `
    <div class="page-header">
      <div>
        <h1>Rentals</h1>
        <p>Bookings and the rental lifecycle: reserve, pick up, return, pay and review.</p>
      </div>
      <a class="btn" routerLink="/rentals/new">New rental</a>
    </div>

    <section class="card flush">
      <div class="card-header">
        <div class="tabs" role="tablist" aria-label="Filter by status">
          @for (tab of tabs; track tab.label) {
            <button
              type="button"
              role="tab"
              class="tab"
              [class.active]="status() === tab.status"
              [attr.aria-selected]="status() === tab.status"
              (click)="status.set(tab.status)"
            >
              {{ tab.label }}
            </button>
          }
        </div>
      </div>
      @if (rentals(); as rentals) {
        <app-rental-table [rentals]="rentals" emptyText="No rentals with this status." />
      } @else {
        <div class="empty">Loading…</div>
      }
    </section>
  `,
  styles: `
    .tabs {
      display: flex;
      flex-wrap: wrap;
      gap: 4px;
      padding-bottom: 4px;
    }
    .tab {
      padding: 6px 12px;
      border: 1px solid var(--border);
      border-radius: 999px;
      background: var(--surface);
      color: var(--muted);
      font: inherit;
      font-weight: 550;
      cursor: pointer;
    }
    .tab.active {
      background: var(--primary-soft);
      border-color: var(--primary);
      color: var(--primary);
    }
  `,
})
export class RentalList {
  private readonly rentalApi = inject(RentalApi);
  private readonly notifier = inject(Notifier);

  protected readonly tabs: { label: string; status: RentalStatus | null }[] = [
    { label: 'All', status: null },
    ...RENTAL_STATUSES.map((status) => ({
      label: status.charAt(0) + status.slice(1).toLowerCase(),
      status,
    })),
  ];

  protected readonly status = signal<RentalStatus | null>(null);
  protected readonly rentals = signal<Rental[] | null>(null);

  constructor() {
    // The filter is applied by the API: GET /api/rentals?status=...
    effect(() => {
      this.rentalApi.getAll(this.status()).subscribe({
        next: (rentals) => this.rentals.set(rentals),
        error: (error) => this.notifier.error(error),
      });
    });
  }
}
