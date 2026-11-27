import { Pipe, PipeTransform } from '@angular/core';

const FORMAT = new Intl.NumberFormat('ro-RO', {
  minimumFractionDigits: 2,
  maximumFractionDigits: 2,
});

/** Formats an amount in lei, e.g. 1152 -> "1.152,00 lei". */
@Pipe({ name: 'lei' })
export class LeiPipe implements PipeTransform {
  transform(value: number | null | undefined): string {
    return value == null ? '-' : `${FORMAT.format(value)} lei`;
  }
}
