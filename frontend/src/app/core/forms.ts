import { AbstractControl } from '@angular/forms';

/** The message shown under a form field after the user has touched it. */
export function validationMessage(control: AbstractControl): string | null {
  const errors = control.errors;
  if (!control.touched || !errors) {
    return null;
  }
  if (errors['required']) {
    return 'Required';
  }
  if (errors['email']) {
    return 'Must be a valid email address';
  }
  if (errors['min']) {
    return `Must be at least ${errors['min'].min}`;
  }
  if (errors['max']) {
    return `Must be at most ${errors['max'].max}`;
  }
  if (errors['maxlength']) {
    return `At most ${errors['maxlength'].requiredLength} characters`;
  }
  if (errors['pattern']) {
    return 'Invalid format';
  }
  return 'Invalid value';
}

/** Optional numeric query parameter, e.g. ?carId=3 */
export function optionalNumber(value: string | number | undefined): number | undefined {
  return value === undefined || value === '' ? undefined : Number(value);
}
