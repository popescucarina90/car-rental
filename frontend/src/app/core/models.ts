// Types of the REST API (same fields as the DTOs of the Spring Boot application)

export type CarCategory = 'ECONOMY' | 'COMPACT' | 'SUV' | 'PREMIUM';
export const CAR_CATEGORIES: CarCategory[] = ['ECONOMY', 'COMPACT', 'SUV', 'PREMIUM'];

export type CarStatus = 'AVAILABLE' | 'RENTED' | 'MAINTENANCE';
export const CAR_STATUSES: CarStatus[] = ['AVAILABLE', 'RENTED', 'MAINTENANCE'];

export type RentalStatus = 'RESERVED' | 'ACTIVE' | 'COMPLETED' | 'CANCELLED';
export const RENTAL_STATUSES: RentalStatus[] = ['RESERVED', 'ACTIVE', 'COMPLETED', 'CANCELLED'];

export type PaymentMethod = 'CARD' | 'CASH';
export const PAYMENT_METHODS: PaymentMethod[] = ['CARD', 'CASH'];

// Dates are sent as ISO strings, e.g. "2026-12-01"
export type IsoDate = string;

export interface Branch {
  id: number;
  name: string;
  city: string;
  address: string;
}

export type BranchRequest = Omit<Branch, 'id'>;

export interface Car {
  id: number;
  plateNumber: string;
  brand: string;
  model: string;
  category: CarCategory;
  dailyRate: number;
  mileage: number;
  status: CarStatus;
  branch: Branch;
}

export interface CarRequest {
  plateNumber: string;
  brand: string;
  model: string;
  category: CarCategory;
  dailyRate: number;
  mileage: number;
  branchId: number;
}

export interface Extra {
  id: number;
  name: string;
  pricePerDay: number;
}

export interface DrivingLicense {
  id: number;
  licenseNumber: string;
  issueDate: IsoDate;
  expiryDate: IsoDate;
}

export interface Customer {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  phone: string;
  birthDate: IsoDate;
  drivingLicense: DrivingLicense;
}

export interface CustomerRequest extends Omit<Customer, 'id' | 'drivingLicense'> {
  drivingLicense: Omit<DrivingLicense, 'id'>;
}

export interface Rental {
  id: number;
  customerId: number;
  customerName: string;
  carId: number;
  carPlateNumber: string;
  pickupBranch: string;
  returnBranch: string;
  startDate: IsoDate;
  endDate: IsoDate;
  actualReturnDate: IsoDate | null;
  extras: string[];
  status: RentalStatus;
  totalPrice: number;
  lateFee: number;
}

export interface RentalRequest {
  customerId: number;
  carId: number;
  returnBranchId: number;
  startDate: IsoDate;
  endDate: IsoDate;
  extraIds: number[];
}

export interface Payment {
  id: number;
  rentalId: number;
  amount: number;
  method: PaymentMethod;
  paymentDate: IsoDate;
}

export interface PaymentRequest {
  amount: number;
  method: PaymentMethod;
}

export interface Review {
  id: number;
  rentalId: number;
  customerName: string;
  rating: number;
  comment: string | null;
  reviewDate: IsoDate;
}

export interface ReviewRequest {
  rating: number;
  comment: string | null;
}

// Body of every 4xx response (ErrorResponse built by GlobalExceptionHandler)
export interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
}
