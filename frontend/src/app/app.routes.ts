import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    title: 'Overview',
    loadComponent: () => import('./pages/overview/overview').then((m) => m.Overview),
  },
  // F1 - customers
  {
    path: 'customers',
    title: 'Customers',
    loadComponent: () => import('./pages/customers/customer-list').then((m) => m.CustomerList),
  },
  {
    path: 'customers/:id',
    title: 'Customer',
    loadComponent: () => import('./pages/customers/customer-detail').then((m) => m.CustomerDetail),
  },
  // F2 - fleet
  {
    path: 'cars',
    title: 'Fleet',
    loadComponent: () => import('./pages/fleet/car-list').then((m) => m.CarList),
  },
  {
    path: 'search',
    title: 'Find a car',
    loadComponent: () => import('./pages/fleet/car-search').then((m) => m.CarSearch),
  },
  {
    path: 'cars/:id',
    title: 'Car',
    loadComponent: () => import('./pages/fleet/car-detail').then((m) => m.CarDetail),
  },
  {
    path: 'branches',
    title: 'Branches & extras',
    loadComponent: () => import('./pages/fleet/branch-list').then((m) => m.BranchList),
  },
  // F3 - rentals, F4 - payments and F5 - reviews (on the rental page)
  {
    path: 'rentals',
    title: 'Rentals',
    loadComponent: () => import('./pages/rentals/rental-list').then((m) => m.RentalList),
  },
  {
    path: 'rentals/new',
    title: 'New rental',
    loadComponent: () => import('./pages/rentals/rental-form').then((m) => m.RentalForm),
  },
  {
    path: 'rentals/:id',
    title: 'Rental',
    loadComponent: () => import('./pages/rentals/rental-detail').then((m) => m.RentalDetail),
  },
  { path: '**', redirectTo: '' },
];
