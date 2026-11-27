import { Component, computed, effect, inject, input, numberAttribute, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { FleetApi } from '../../core/fleet-api';
import { Car, Review } from '../../core/models';
import { Notifier } from '../../core/notifier';
import { ReviewApi } from '../../core/review-api';
import { LeiPipe } from '../../shared/lei.pipe';
import { Stars } from '../../shared/stars';
import { StatusBadge } from '../../shared/status-badge';

/** F2 - details of a car, with its reviews (F5). */
@Component({
  selector: 'app-car-detail',
  imports: [RouterLink, StatusBadge, LeiPipe, Stars],
  template: `
    @if (car(); as car) {
      <div class="page-header">
        <div>
          <a routerLink="/cars" class="small">← Fleet</a>
          <h1>{{ car.brand }} {{ car.model }}</h1>
          <p class="row">
            <span class="mono">{{ car.plateNumber }}</span>
            <app-status-badge [status]="car.status" />
          </p>
        </div>
        @if (car.status !== 'MAINTENANCE') {
          <a class="btn" routerLink="/rentals/new" [queryParams]="{ carId: car.id }"
            >Book this car</a
          >
        }
      </div>

      <div class="grid-2">
        <section class="card">
          <h2 class="card-header">Details</h2>
          <dl class="details">
            <dt>Category</dt>
            <dd>{{ car.category }}</dd>
            <dt>Daily rate</dt>
            <dd>{{ car.dailyRate | lei }}</dd>
            <dt>Mileage</dt>
            <dd class="mono">{{ car.mileage }} km</dd>
            <dt>Branch</dt>
            <dd>{{ car.branch.name }}, {{ car.branch.address }}, {{ car.branch.city }}</dd>
          </dl>
        </section>

        <section class="card">
          <div class="card-header">
            <h2>Reviews</h2>
            @if (averageRating(); as average) {
              <span><app-stars [rating]="average" /> {{ average.toFixed(1) }} / 5</span>
            }
          </div>
          @for (review of reviews(); track review.id) {
            <article class="review">
              <div class="row">
                <app-stars [rating]="review.rating" />
                <strong>{{ review.customerName }}</strong>
                <span class="muted small"
                  >{{ review.reviewDate }} ·
                  <a [routerLink]="['/rentals', review.rentalId]"
                    >rental #{{ review.rentalId }}</a
                  ></span
                >
              </div>
              @if (review.comment) {
                <p>{{ review.comment }}</p>
              }
            </article>
          } @empty {
            <p class="muted">No reviews yet.</p>
          }
        </section>
      </div>
    } @else {
      <div class="empty">Loading…</div>
    }
  `,
  styles: `
    .review + .review {
      border-top: 1px solid var(--border);
      margin-top: 12px;
      padding-top: 12px;
    }
    .review p {
      margin: 6px 0 0;
    }
  `,
})
export class CarDetail {
  private readonly fleetApi = inject(FleetApi);
  private readonly reviewApi = inject(ReviewApi);
  private readonly notifier = inject(Notifier);

  readonly id = input.required({ transform: numberAttribute });

  protected readonly car = signal<Car | null>(null);
  protected readonly reviews = signal<Review[]>([]);

  protected readonly averageRating = computed(() => {
    const reviews = this.reviews();
    return reviews.length
      ? reviews.reduce((sum, review) => sum + review.rating, 0) / reviews.length
      : null;
  });

  constructor() {
    effect(() => this.load(this.id()));
  }

  private load(id: number): void {
    forkJoin({ car: this.fleetApi.getCar(id), reviews: this.reviewApi.getForCar(id) }).subscribe({
      next: ({ car, reviews }) => {
        this.car.set(car);
        this.reviews.set(reviews);
      },
      error: (error) => this.notifier.error(error),
    });
  }
}
