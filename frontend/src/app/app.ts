import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { Notifier } from './core/notifier';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  protected readonly notifier = inject(Notifier);

  protected readonly links = [
    { path: '/', label: 'Overview', exact: true },
    { path: '/search', label: 'Find a car', exact: true },
    { path: '/rentals', label: 'Rentals', exact: false },
    { path: '/customers', label: 'Customers', exact: false },
    { path: '/cars', label: 'Fleet', exact: false },
    { path: '/branches', label: 'Branches & extras', exact: true },
  ];
}
