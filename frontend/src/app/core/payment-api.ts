import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Payment, PaymentRequest } from './models';

/** F4 - payments */
@Injectable({ providedIn: 'root' })
export class PaymentApi {
  private readonly http = inject(HttpClient);

  pay(rentalId: number, request: PaymentRequest) {
    return this.http.post<Payment>(`/api/rentals/${rentalId}/payment`, request);
  }

  get(rentalId: number) {
    return this.http.get<Payment>(`/api/rentals/${rentalId}/payment`);
  }
}
