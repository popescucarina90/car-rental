import { IsoDate } from './models';

const MS_PER_DAY = 24 * 60 * 60 * 1000;

/** Today's date in the local time zone, e.g. "2026-12-01". */
export function today(): IsoDate {
  return toIso(new Date());
}

export function addDays(date: IsoDate, days: number): IsoDate {
  const result = fromIso(date);
  result.setUTCDate(result.getUTCDate() + days);
  return result.toISOString().slice(0, 10);
}

/** Number of days from start to end (negative when end is before start). */
export function daysBetween(start: IsoDate, end: IsoDate): number {
  return Math.round((fromIso(end).getTime() - fromIso(start).getTime()) / MS_PER_DAY);
}

function toIso(date: Date): IsoDate {
  const local = new Date(date.getTime() - date.getTimezoneOffset() * 60_000);
  return local.toISOString().slice(0, 10);
}

function fromIso(date: IsoDate): Date {
  return new Date(`${date}T00:00:00Z`);
}
