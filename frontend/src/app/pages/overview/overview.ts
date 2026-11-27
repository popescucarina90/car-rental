import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { FleetApi } from '../../core/fleet-api';
import { Car, CarStatus, Rental } from '../../core/models';
import { Notifier } from '../../core/notifier';
import { RentalApi } from '../../core/rental-api';
import { isLate } from '../../core/rental-rules';
import { RentalTable } from '../../shared/rental-table';

@Component({
  selector: 'app-overview',
  imports: [RouterLink, RentalTable],
  templateUrl: './overview.html',
})
export class Overview {
  private readonly fleetApi = inject(FleetApi);
  private readonly rentalApi = inject(RentalApi);
  private readonly notifier = inject(Notifier);

  private readonly cars = signal<Car[]>([]);
  private readonly rentals = signal<Rental[]>([]);
  protected readonly loaded = signal(false);

  protected readonly stats = computed(() => {
    const carsWith = (status: CarStatus) =>
      this.cars().filter((car) => car.status === status).length;
    const rentals = this.rentals();
    return [
      { label: 'Cars available', value: carsWith('AVAILABLE'), link: '/cars' },
      { label: 'Cars rented', value: carsWith('RENTED'), link: '/cars' },
      { label: 'Cars in maintenance', value: carsWith('MAINTENANCE'), link: '/cars' },
      {
        label: 'Upcoming bookings',
        value: rentals.filter((rental) => rental.status === 'RESERVED').length,
        link: '/rentals',
      },
      {
        label: 'Active rentals',
        value: rentals.filter((rental) => rental.status === 'ACTIVE').length,
        link: '/rentals',
      },
      { label: 'Late returns', value: rentals.filter(isLate).length, link: '/rentals' },
    ];
  });

  // ACTIVE rentals, the ones that should be returned first at the top
  protected readonly dueBack = computed(() =>
    this.rentals()
      .filter((rental) => rental.status === 'ACTIVE')
      .sort((a, b) => a.endDate.localeCompare(b.endDate)),
  );

  // RESERVED rentals, the next pickups at the top
  protected readonly upcoming = computed(() =>
    this.rentals()
      .filter((rental) => rental.status === 'RESERVED')
      .sort((a, b) => a.startDate.localeCompare(b.startDate)),
  );

  constructor() {
    forkJoin({ cars: this.fleetApi.getCars(), rentals: this.rentalApi.getAll() }).subscribe({
      next: ({ cars, rentals }) => {
        this.cars.set(cars);
        this.rentals.set(rentals);
        this.loaded.set(true);
      },
      error: (error) => this.notifier.error(error),
    });
  }
}
