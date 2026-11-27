import { Component, computed, inject, signal } from '@angular/core';
import {
  FormsModule,
  NonNullableFormBuilder,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { FleetApi } from '../../core/fleet-api';
import { validationMessage } from '../../core/forms';
import {
  Branch,
  CAR_CATEGORIES,
  CAR_STATUSES,
  Car,
  CarCategory,
  CarStatus,
} from '../../core/models';
import { Notifier } from '../../core/notifier';
import { LeiPipe } from '../../shared/lei.pipe';
import { StatusBadge } from '../../shared/status-badge';

/** F2 - the whole fleet: add cars and send them to maintenance or back (BR-04). */
@Component({
  selector: 'app-car-list',
  imports: [ReactiveFormsModule, FormsModule, RouterLink, StatusBadge, LeiPipe],
  templateUrl: './car-list.html',
})
export class CarList {
  private readonly fleetApi = inject(FleetApi);
  private readonly notifier = inject(Notifier);
  private readonly router = inject(Router);

  protected readonly categories = CAR_CATEGORIES;
  protected readonly statuses = CAR_STATUSES;
  protected readonly error = validationMessage;

  protected readonly cars = signal<Car[]>([]);
  protected readonly branches = signal<Branch[]>([]);
  protected readonly loaded = signal(false);
  protected readonly showForm = signal(false);
  protected readonly saving = signal(false);

  // Filters of the table
  protected readonly statusFilter = signal<CarStatus | ''>('');
  protected readonly branchFilter = signal<number | ''>('');

  protected readonly filteredCars = computed(() => {
    const status = this.statusFilter();
    const branchId = this.branchFilter();
    return this.cars().filter(
      (car) => (!status || car.status === status) && (!branchId || car.branch.id === branchId),
    );
  });

  protected readonly form = inject(NonNullableFormBuilder).group({
    plateNumber: ['', [Validators.required, Validators.pattern(/^[A-Z]{1,2} \d{2,3} [A-Z]{3}$/)]],
    brand: ['', [Validators.required, Validators.maxLength(50)]],
    model: ['', [Validators.required, Validators.maxLength(50)]],
    category: ['ECONOMY' as CarCategory, Validators.required],
    dailyRate: [150, [Validators.required, Validators.min(1)]],
    mileage: [0, [Validators.required, Validators.min(0)]],
    branchId: [0, [Validators.required, Validators.min(1)]],
  });

  constructor() {
    forkJoin({ cars: this.fleetApi.getCars(), branches: this.fleetApi.getBranches() }).subscribe({
      next: ({ cars, branches }) => {
        this.cars.set(cars);
        this.branches.set(branches);
        this.loaded.set(true);
      },
      error: (error) => this.notifier.error(error),
    });
  }

  protected open(car: Car): void {
    this.router.navigate(['/cars', car.id]);
  }

  protected toggleForm(): void {
    this.showForm.update((show) => !show);
  }

  protected addCar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    this.fleetApi.addCar(this.form.getRawValue()).subscribe({
      next: (car) => {
        this.cars.update((cars) => [...cars, car]);
        this.notifier.success(`${car.brand} ${car.model} (${car.plateNumber}) added to the fleet`);
        this.form.reset();
        this.showForm.set(false);
        this.saving.set(false);
      },
      error: (error) => {
        this.notifier.error(error);
        this.saving.set(false);
      },
    });
  }

  // BR-04: only AVAILABLE <-> MAINTENANCE, a rented car keeps its status
  protected changeStatus(car: Car, status: CarStatus, event: Event): void {
    event.stopPropagation();
    this.fleetApi.changeStatus(car.id, status).subscribe({
      next: (updated) => {
        this.cars.update((cars) => cars.map((item) => (item.id === updated.id ? updated : item)));
        this.notifier.success(`${updated.plateNumber} is now ${updated.status.toLowerCase()}`);
      },
      error: (error) => this.notifier.error(error),
    });
  }
}
