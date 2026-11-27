import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { CustomerApi } from '../../core/customer-api';
import { validationMessage } from '../../core/forms';
import { Customer } from '../../core/models';
import { Notifier } from '../../core/notifier';

/** F1 - list of customers and registration of a new customer (BR-01). */
@Component({
  selector: 'app-customer-list',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './customer-list.html',
})
export class CustomerList {
  private readonly customerApi = inject(CustomerApi);
  private readonly notifier = inject(Notifier);
  private readonly router = inject(Router);

  protected readonly customers = signal<Customer[]>([]);
  protected readonly loaded = signal(false);
  protected readonly showForm = signal(false);
  protected readonly saving = signal(false);
  protected readonly error = validationMessage;

  protected readonly form = inject(NonNullableFormBuilder).group({
    firstName: ['', [Validators.required, Validators.maxLength(50)]],
    lastName: ['', [Validators.required, Validators.maxLength(50)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(100)]],
    phone: ['', [Validators.required, Validators.pattern(/^07\d{8}$/)]],
    birthDate: ['', Validators.required],
    licenseNumber: ['', [Validators.required, Validators.maxLength(20)]],
    issueDate: ['', Validators.required],
    expiryDate: ['', Validators.required],
  });

  constructor() {
    this.customerApi.getAll().subscribe({
      next: (customers) => {
        this.customers.set(customers);
        this.loaded.set(true);
      },
      error: (error) => this.notifier.error(error),
    });
  }

  protected open(customer: Customer): void {
    this.router.navigate(['/customers', customer.id]);
  }

  protected toggleForm(): void {
    this.showForm.update((show) => !show);
  }

  // The age of the customer and of the license are checked by the API (BR-01)
  protected register(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const { licenseNumber, issueDate, expiryDate, ...customer } = this.form.getRawValue();
    this.saving.set(true);
    this.customerApi
      .register({ ...customer, drivingLicense: { licenseNumber, issueDate, expiryDate } })
      .subscribe({
        next: (created) => {
          this.customers.update((customers) => [...customers, created]);
          this.notifier.success(`Customer ${created.firstName} ${created.lastName} registered`);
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
}
