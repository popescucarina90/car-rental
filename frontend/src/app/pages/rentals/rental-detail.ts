import { Component, computed, effect, inject, input, numberAttribute, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Observable, forkJoin, of, switchMap } from 'rxjs';
import { daysBetween } from '../../core/dates';
import { FleetApi } from '../../core/fleet-api';
import { validationMessage } from '../../core/forms';
import { nullIfNotFound } from '../../core/http-errors';
import { Car, PAYMENT_METHODS, PaymentMethod, Payment, Rental, Review } from '../../core/models';
import { Notifier } from '../../core/notifier';
import { PaymentApi } from '../../core/payment-api';
import { RentalApi } from '../../core/rental-api';
import { ReviewApi } from '../../core/review-api';
import { displayStatus, estimateLateFee, isLate } from '../../core/rental-rules';
import { LeiPipe } from '../../shared/lei.pipe';
import { Stars } from '../../shared/stars';
import { StatusBadge } from '../../shared/status-badge';

interface RentalPage {
  rental: Rental;
  car: Car;
  payment: Payment | null;
  review: Review | null;
}

/** F3 lifecycle (cancel, pick up, return), F4 payment and F5 review of one rental. */
@Component({
  selector: 'app-rental-detail',
  imports: [ReactiveFormsModule, RouterLink, StatusBadge, LeiPipe, Stars],
  templateUrl: './rental-detail.html',
  styleUrl: './rental-detail.css',
})
export class RentalDetail {
  private readonly rentalApi = inject(RentalApi);
  private readonly fleetApi = inject(FleetApi);
  private readonly paymentApi = inject(PaymentApi);
  private readonly reviewApi = inject(ReviewApi);
  private readonly notifier = inject(Notifier);
  private readonly fb = inject(NonNullableFormBuilder);

  readonly id = input.required({ transform: numberAttribute });

  protected readonly page = signal<RentalPage | null>(null);
  protected readonly busy = signal(false);
  protected readonly confirmCancel = signal(false);
  protected readonly paymentMethods = PAYMENT_METHODS;
  protected readonly ratings = [5, 4, 3, 2, 1];
  protected readonly error = validationMessage;
  protected readonly displayStatus = displayStatus;
  protected readonly isLate = isLate;

  protected readonly returnForm = this.fb.group({
    mileage: [0, [Validators.required, Validators.min(0)]],
  });
  protected readonly paymentForm = this.fb.group({
    amount: [0, [Validators.required, Validators.min(0.01)]],
    method: ['CARD' as PaymentMethod, Validators.required],
  });
  protected readonly reviewForm = this.fb.group({
    rating: [5, [Validators.required, Validators.min(1), Validators.max(5)]],
    comment: ['', Validators.maxLength(500)],
  });

  protected readonly days = computed(() => {
    const rental = this.page()?.rental;
    return rental ? daysBetween(rental.startDate, rental.endDate) : 0;
  });

  protected readonly lateFee = computed(() => {
    const page = this.page();
    return page && isLate(page.rental)
      ? estimateLateFee(page.car.dailyRate, page.rental.endDate)
      : 0;
  });

  // Progress of the rental: reserved -> picked up -> returned -> paid -> reviewed
  protected readonly steps = computed(() => {
    const page = this.page();
    if (!page) {
      return [];
    }
    const status = page.rental.status;
    const done = [
      true,
      status === 'ACTIVE' || status === 'COMPLETED',
      status === 'COMPLETED',
      !!page.payment,
      !!page.review,
    ];
    return ['Reserved', 'Picked up', 'Returned', 'Paid', 'Reviewed'].map((label, index) => ({
      label,
      done: done[index],
    }));
  });

  constructor() {
    effect(() => this.load(this.id()));
  }

  protected pickUp(rental: Rental): void {
    this.run(
      this.rentalApi.pickUp(rental.id),
      () => `The car ${rental.carPlateNumber} was picked up`,
    );
  }

  protected cancel(rental: Rental): void {
    this.confirmCancel.set(false);
    this.run(this.rentalApi.cancel(rental.id), () => `Rental #${rental.id} was cancelled`);
  }

  protected returnCar(rental: Rental): void {
    if (this.returnForm.invalid) {
      this.returnForm.markAllAsTouched();
      return;
    }
    this.run(
      this.rentalApi.returnCar(rental.id, this.returnForm.getRawValue().mileage),
      (returned) =>
        returned.lateFee > 0
          ? `The car was returned late, a late fee of ${returned.lateFee} lei was added`
          : 'The car was returned on time',
    );
  }

  protected pay(rental: Rental): void {
    if (this.paymentForm.invalid) {
      this.paymentForm.markAllAsTouched();
      return;
    }
    this.run(
      this.paymentApi.pay(rental.id, this.paymentForm.getRawValue()),
      (payment) => `Payment of ${payment.amount} lei registered`,
    );
  }

  protected addReview(rental: Rental): void {
    if (this.reviewForm.invalid) {
      this.reviewForm.markAllAsTouched();
      return;
    }
    const { rating, comment } = this.reviewForm.getRawValue();
    this.run(
      this.reviewApi.add(rental.id, { rating, comment: comment || null }),
      () => 'Thank you for the review',
    );
  }

  /** Runs an action of the API, shows its result and reloads the rental. */
  private run<T>(action: Observable<T>, successMessage: (result: T) => string): void {
    this.busy.set(true);
    action.subscribe({
      next: (result) => {
        this.notifier.success(successMessage(result));
        this.busy.set(false);
        this.load(this.id());
      },
      error: (error) => {
        this.notifier.error(error);
        this.busy.set(false);
      },
    });
  }

  private load(id: number): void {
    this.rentalApi
      .get(id)
      .pipe(
        switchMap((rental) => {
          const completed = rental.status === 'COMPLETED';
          return forkJoin({
            rental: of(rental),
            car: this.fleetApi.getCar(rental.carId),
            payment: completed ? this.paymentApi.get(id).pipe(nullIfNotFound()) : of(null),
            review: completed ? this.reviewApi.get(id).pipe(nullIfNotFound()) : of(null),
          });
        }),
      )
      .subscribe({
        next: (page) => {
          this.page.set(page);
          this.returnForm.reset({ mileage: page.car.mileage });
          this.paymentForm.reset({ amount: page.rental.totalPrice, method: 'CARD' });
          this.reviewForm.reset({ rating: 5, comment: '' });
        },
        error: (error) => this.notifier.error(error),
      });
  }
}
