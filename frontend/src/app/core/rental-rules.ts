import { daysBetween, today } from './dates';
import { IsoDate, Rental } from './models';

// Same values as the business rules of the API (RentalService)
export const MAX_RENTAL_DAYS = 30;
const LONG_RENTAL_DAYS = 7;
const LONG_RENTAL_PRICE_FACTOR = 0.9;
const LATE_FEE_FACTOR = 1.5;

/** BR-06 - the price shown before booking; the API calculates the final one. */
export function estimatePrice(dailyRate: number, extrasPerDay: number, days: number): number {
  const price = (dailyRate + extrasPerDay) * days;
  return days >= LONG_RENTAL_DAYS ? price * LONG_RENTAL_PRICE_FACTOR : price;
}

export function hasLongRentalDiscount(days: number): boolean {
  return days >= LONG_RENTAL_DAYS;
}

/** An ACTIVE rental whose end date has passed: the late fee applies on return (BR-08). */
export function isLate(rental: Rental): boolean {
  return rental.status === 'ACTIVE' && daysBetween(rental.endDate, today()) > 0;
}

/** BR-08 - the late fee if the car is returned today: 150% of the daily rate for each day of delay. */
export function estimateLateFee(dailyRate: number, endDate: IsoDate): number {
  return dailyRate * LATE_FEE_FACTOR * Math.max(0, daysBetween(endDate, today()));
}

/** The status shown in the GUI: ACTIVE rentals that are late are shown as LATE. */
export function displayStatus(rental: Rental): string {
  return isLate(rental) ? 'LATE' : rental.status;
}
