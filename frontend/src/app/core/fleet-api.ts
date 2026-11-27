import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import {
  Branch,
  BranchRequest,
  Car,
  CarCategory,
  CarRequest,
  CarStatus,
  Extra,
  IsoDate,
} from './models';

export interface AvailabilityQuery {
  startDate: IsoDate;
  endDate: IsoDate;
  // Empty values mean "any city" / "any category"
  city?: string;
  category?: CarCategory | '';
}

/** F2 - fleet: branches, cars and extras */
@Injectable({ providedIn: 'root' })
export class FleetApi {
  private readonly http = inject(HttpClient);

  getBranches() {
    return this.http.get<Branch[]>('/api/branches');
  }

  addBranch(request: BranchRequest) {
    return this.http.post<Branch>('/api/branches', request);
  }

  getCars() {
    return this.http.get<Car[]>('/api/cars');
  }

  getCar(id: number) {
    return this.http.get<Car>(`/api/cars/${id}`);
  }

  addCar(request: CarRequest) {
    return this.http.post<Car>('/api/cars', request);
  }

  findAvailableCars(query: AvailabilityQuery) {
    let params = new HttpParams().set('startDate', query.startDate).set('endDate', query.endDate);
    if (query.city) {
      params = params.set('city', query.city);
    }
    if (query.category) {
      params = params.set('category', query.category);
    }
    return this.http.get<Car[]>('/api/cars/available', { params });
  }

  changeStatus(id: number, status: CarStatus) {
    return this.http.patch<Car>(`/api/cars/${id}/status`, { status });
  }

  getExtras() {
    return this.http.get<Extra[]>('/api/extras');
  }
}
