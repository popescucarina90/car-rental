import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Customer, CustomerRequest } from './models';

/** F1 - customers */
@Injectable({ providedIn: 'root' })
export class CustomerApi {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/customers';

  getAll() {
    return this.http.get<Customer[]>(this.url);
  }

  get(id: number) {
    return this.http.get<Customer>(`${this.url}/${id}`);
  }

  register(request: CustomerRequest) {
    return this.http.post<Customer>(this.url, request);
  }
}
