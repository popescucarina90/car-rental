import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Rental, RentalRequest, RentalStatus } from './models';

/** F3 - rentals and their lifecycle */
@Injectable({ providedIn: 'root' })
export class RentalApi {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/rentals';

  getAll(status?: RentalStatus | null) {
    const params = status ? new HttpParams().set('status', status) : undefined;
    return this.http.get<Rental[]>(this.url, { params });
  }

  get(id: number) {
    return this.http.get<Rental>(`${this.url}/${id}`);
  }

  getForCustomer(customerId: number) {
    return this.http.get<Rental[]>(`/api/customers/${customerId}/rentals`);
  }

  create(request: RentalRequest) {
    return this.http.post<Rental>(this.url, request);
  }

  cancel(id: number) {
    return this.http.patch<Rental>(`${this.url}/${id}/cancel`, null);
  }

  pickUp(id: number) {
    return this.http.patch<Rental>(`${this.url}/${id}/pickup`, null);
  }

  returnCar(id: number, mileage: number) {
    return this.http.patch<Rental>(`${this.url}/${id}/return`, { mileage });
  }
}
