import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Review, ReviewRequest } from './models';

/** F5 - reviews */
@Injectable({ providedIn: 'root' })
export class ReviewApi {
  private readonly http = inject(HttpClient);

  add(rentalId: number, request: ReviewRequest) {
    return this.http.post<Review>(`/api/rentals/${rentalId}/review`, request);
  }

  get(rentalId: number) {
    return this.http.get<Review>(`/api/rentals/${rentalId}/review`);
  }

  getForCar(carId: number) {
    return this.http.get<Review[]>(`/api/cars/${carId}/reviews`);
  }
}
