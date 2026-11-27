import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { FleetApi } from '../../core/fleet-api';
import { validationMessage } from '../../core/forms';
import { Branch, Extra } from '../../core/models';
import { Notifier } from '../../core/notifier';
import { LeiPipe } from '../../shared/lei.pipe';

/** F2 - the branches of the company and the extra options offered with a rental. */
@Component({
  selector: 'app-branch-list',
  imports: [ReactiveFormsModule, LeiPipe],
  template: `
    <div class="page-header">
      <div>
        <h1>Branches & extras</h1>
        <p>
          Where the cars are picked up and returned, and the options that can be added to a rental.
        </p>
      </div>
    </div>

    <div class="grid-2">
      <div class="stack">
        <section class="card flush">
          <div class="card-header"><h2>Branches</h2></div>
          <div class="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>#</th>
                  <th>Name</th>
                  <th>City</th>
                  <th>Address</th>
                </tr>
              </thead>
              <tbody>
                @for (branch of branches(); track branch.id) {
                  <tr>
                    <td>{{ branch.id }}</td>
                    <td>{{ branch.name }}</td>
                    <td>{{ branch.city }}</td>
                    <td>{{ branch.address }}</td>
                  </tr>
                }
              </tbody>
            </table>
          </div>
        </section>

        <form class="card" [formGroup]="form" (ngSubmit)="addBranch()">
          <h2 class="card-header">Add branch</h2>
          <div class="form-grid">
            <div class="field">
              <label for="name">Name</label>
              <input id="name" formControlName="name" placeholder="Timisoara Nord" />
              <span class="field-error">{{ error(form.controls.name) }}</span>
            </div>
            <div class="field">
              <label for="city">City</label>
              <input id="city" formControlName="city" />
              <span class="field-error">{{ error(form.controls.city) }}</span>
            </div>
            <div class="field span-all">
              <label for="address">Address</label>
              <input id="address" formControlName="address" />
              <span class="field-error">{{ error(form.controls.address) }}</span>
            </div>
          </div>
          <div class="form-actions">
            <button type="submit" class="btn" [disabled]="saving()">Add branch</button>
          </div>
        </form>
      </div>

      <section class="card flush">
        <div class="card-header"><h2>Extras</h2></div>
        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Option</th>
                <th class="num">Price per day</th>
              </tr>
            </thead>
            <tbody>
              @for (extra of extras(); track extra.id) {
                <tr>
                  <td>{{ extra.name }}</td>
                  <td class="num">{{ extra.pricePerDay | lei }}</td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      </section>
    </div>
  `,
})
export class BranchList {
  private readonly fleetApi = inject(FleetApi);
  private readonly notifier = inject(Notifier);

  protected readonly branches = signal<Branch[]>([]);
  protected readonly extras = signal<Extra[]>([]);
  protected readonly saving = signal(false);
  protected readonly error = validationMessage;

  protected readonly form = inject(NonNullableFormBuilder).group({
    name: ['', [Validators.required, Validators.maxLength(100)]],
    city: ['', [Validators.required, Validators.maxLength(50)]],
    address: ['', [Validators.required, Validators.maxLength(200)]],
  });

  constructor() {
    forkJoin({
      branches: this.fleetApi.getBranches(),
      extras: this.fleetApi.getExtras(),
    }).subscribe({
      next: ({ branches, extras }) => {
        this.branches.set(branches);
        this.extras.set(extras);
      },
      error: (error) => this.notifier.error(error),
    });
  }

  protected addBranch(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    this.fleetApi.addBranch(this.form.getRawValue()).subscribe({
      next: (branch) => {
        this.branches.update((branches) => [...branches, branch]);
        this.notifier.success(`Branch ${branch.name} added`);
        this.form.reset();
        this.saving.set(false);
      },
      error: (error) => {
        this.notifier.error(error);
        this.saving.set(false);
      },
    });
  }
}
