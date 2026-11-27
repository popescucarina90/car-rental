import { Component, computed, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { addDays, daysBetween, today } from '../../core/dates';
import { FleetApi } from '../../core/fleet-api';
import { CAR_CATEGORIES, Car, CarCategory } from '../../core/models';
import { Notifier } from '../../core/notifier';
import { estimatePrice } from '../../core/rental-rules';
import { LeiPipe } from '../../shared/lei.pipe';

/** F2 - search the cars that are free in a period, optionally in a city and category (BR-04). */
@Component({
  selector: 'app-car-search',
  imports: [ReactiveFormsModule, RouterLink, LeiPipe],
  templateUrl: './car-search.html',
  styles: `
    .results {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
      gap: 16px;
    }
    .result {
      display: grid;
      gap: 10px;
    }
    .result h3 {
      font-size: 1.05rem;
    }
    .price {
      font-size: 1.25rem;
      font-weight: 650;
    }
  `,
})
export class CarSearch {
  private readonly fleetApi = inject(FleetApi);
  private readonly notifier = inject(Notifier);

  protected readonly categories = CAR_CATEGORIES;
  protected readonly cities = signal<string[]>([]);
  protected readonly cars = signal<Car[] | null>(null);
  // The period of the last search, used for the prices and the booking links
  protected readonly searched = signal({ startDate: '', endDate: '', days: 0 });

  protected readonly form = inject(NonNullableFormBuilder).group({
    startDate: [addDays(today(), 1), Validators.required],
    endDate: [addDays(today(), 4), Validators.required],
    city: [''],
    category: ['' as CarCategory | ''],
  });

  protected readonly resultTitle = computed(() => {
    const count = this.cars()?.length ?? 0;
    return `${count} car${count === 1 ? '' : 's'} available for ${this.searched().days} day(s)`;
  });

  constructor() {
    this.fleetApi.getBranches().subscribe({
      next: (branches) =>
        this.cities.set([...new Set(branches.map((branch) => branch.city))].sort()),
      error: (error) => this.notifier.error(error),
    });
    this.search();
  }

  protected search(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const query = this.form.getRawValue();
    this.fleetApi.findAvailableCars(query).subscribe({
      next: (cars) => {
        this.cars.set(cars);
        const days = daysBetween(query.startDate, query.endDate);
        this.searched.set({ startDate: query.startDate, endDate: query.endDate, days });
      },
      error: (error) => this.notifier.error(error),
    });
  }

  protected price(car: Car): number {
    return estimatePrice(car.dailyRate, 0, this.searched().days);
  }
}
