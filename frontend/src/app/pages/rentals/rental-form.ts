import { Component, OnInit, computed, effect, inject, input, signal } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { catchError, forkJoin, map, of, switchMap } from 'rxjs';
import { CustomerApi } from '../../core/customer-api';
import { addDays, daysBetween, today } from '../../core/dates';
import { FleetApi } from '../../core/fleet-api';
import { optionalNumber, validationMessage } from '../../core/forms';
import { Branch, Customer, Extra } from '../../core/models';
import { Notifier } from '../../core/notifier';
import { RentalApi } from '../../core/rental-api';
import { MAX_RENTAL_DAYS, estimatePrice, hasLongRentalDiscount } from '../../core/rental-rules';
import { LeiPipe } from '../../shared/lei.pipe';

/**
 * F3 - book a car (BR-02 to BR-06). The car, customer and period can come from the query parameters,
 * e.g. /rentals/new?carId=1&startDate=2026-12-01&endDate=2026-12-05
 */
@Component({
  selector: 'app-rental-form',
  imports: [ReactiveFormsModule, RouterLink, LeiPipe],
  templateUrl: './rental-form.html',
  styles: `
    .layout {
      display: grid;
      grid-template-columns: minmax(0, 2fr) minmax(280px, 1fr);
      gap: 20px;
      align-items: start;
    }
    @media (max-width: 860px) {
      .layout {
        grid-template-columns: 1fr;
      }
    }
    .summary {
      position: sticky;
      top: 80px;
    }
    .total {
      font-size: 1.5rem;
      font-weight: 650;
    }
  `,
})
export class RentalForm implements OnInit {
  private readonly customerApi = inject(CustomerApi);
  private readonly fleetApi = inject(FleetApi);
  private readonly rentalApi = inject(RentalApi);
  private readonly notifier = inject(Notifier);
  private readonly router = inject(Router);

  // Optional query parameters
  readonly carId = input(undefined, { transform: optionalNumber });
  readonly customerId = input(undefined, { transform: optionalNumber });
  readonly startDate = input<string>();
  readonly endDate = input<string>();

  protected readonly error = validationMessage;
  protected readonly customers = signal<Customer[]>([]);
  protected readonly branches = signal<Branch[]>([]);
  protected readonly extras = signal<Extra[]>([]);
  protected readonly saving = signal(false);

  protected readonly form = inject(NonNullableFormBuilder).group({
    customerId: [0, Validators.min(1)],
    startDate: [addDays(today(), 1), Validators.required],
    endDate: [addDays(today(), 4), Validators.required],
    carId: [0, Validators.min(1)],
    returnBranchId: [0, Validators.min(1)],
    extraIds: [[] as number[]],
  });

  private readonly value = toSignal(
    this.form.valueChanges.pipe(map(() => this.form.getRawValue())),
    {
      initialValue: this.form.getRawValue(),
    },
  );

  protected readonly days = computed(() =>
    daysBetween(this.value().startDate, this.value().endDate),
  );

  // BR-03, checked again by the API
  protected readonly periodError = computed(() => {
    const { startDate, endDate } = this.value();
    if (!startDate || !endDate) {
      return 'Choose the pickup and return dates';
    }
    if (startDate < today()) {
      return 'The pickup date cannot be in the past';
    }
    if (this.days() < 1) {
      return 'The return date must be after the pickup date';
    }
    if (this.days() > MAX_RENTAL_DAYS) {
      return `A rental can last at most ${MAX_RENTAL_DAYS} days`;
    }
    return null;
  });

  // Cars free in the chosen period (BR-04); searched again when the period changes
  private readonly period = computed(
    () => ({
      startDate: this.value().startDate,
      endDate: this.value().endDate,
      valid: !this.periodError(),
    }),
    {
      equal: (a, b) =>
        a.startDate === b.startDate && a.endDate === b.endDate && a.valid === b.valid,
    },
  );

  protected readonly availableCars = toSignal(
    toObservable(this.period).pipe(
      switchMap((period) =>
        period.valid
          ? this.fleetApi.findAvailableCars(period).pipe(
              catchError((error) => {
                this.notifier.error(error);
                return of([]);
              }),
            )
          : of([]),
      ),
    ),
    { initialValue: [] },
  );

  protected readonly selectedCar = computed(() =>
    this.availableCars().find((car) => car.id === this.value().carId),
  );

  protected readonly selectedCustomer = computed(() =>
    this.customers().find((customer) => customer.id === this.value().customerId),
  );

  // BR-02 - shown before booking, checked by the API
  protected readonly licenseExpiresTooSoon = computed(() => {
    const customer = this.selectedCustomer();
    return !!customer && customer.drivingLicense.expiryDate < this.value().endDate;
  });

  protected readonly extrasPerDay = computed(() =>
    this.extras()
      .filter((extra) => this.value().extraIds.includes(extra.id))
      .reduce((sum, extra) => sum + extra.pricePerDay, 0),
  );

  protected readonly discount = computed(() => hasLongRentalDiscount(this.days()));

  protected readonly estimate = computed(() => {
    const car = this.selectedCar();
    return car && !this.periodError()
      ? estimatePrice(car.dailyRate, this.extrasPerDay(), this.days())
      : null;
  });

  constructor() {
    forkJoin({
      customers: this.customerApi.getAll(),
      branches: this.fleetApi.getBranches(),
      extras: this.fleetApi.getExtras(),
    }).subscribe({
      next: ({ customers, branches, extras }) => {
        this.customers.set(customers);
        this.branches.set(branches);
        this.extras.set(extras);
      },
      error: (error) => this.notifier.error(error),
    });

    // By default the car is returned to the branch where it is picked up
    effect(() => {
      const car = this.selectedCar();
      if (car && this.form.controls.returnBranchId.value === 0) {
        this.form.controls.returnBranchId.setValue(car.branch.id);
      }
    });
  }

  ngOnInit(): void {
    this.form.patchValue({
      customerId: this.customerId() ?? 0,
      carId: this.carId() ?? 0,
      startDate: this.startDate() ?? this.form.controls.startDate.value,
      endDate: this.endDate() ?? this.form.controls.endDate.value,
    });
  }

  protected toggleExtra(id: number, selected: boolean): void {
    const control = this.form.controls.extraIds;
    control.setValue(
      selected ? [...control.value, id] : control.value.filter((extraId) => extraId !== id),
    );
  }

  protected book(): void {
    if (this.form.invalid || this.periodError()) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    this.rentalApi.create(this.form.getRawValue()).subscribe({
      next: (rental) => {
        this.notifier.success(`Rental #${rental.id} booked`);
        this.router.navigate(['/rentals', rental.id]);
      },
      error: (error) => {
        this.notifier.error(error);
        this.saving.set(false);
      },
    });
  }
}
