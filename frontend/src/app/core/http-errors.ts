import { HttpErrorResponse } from '@angular/common/http';
import { Observable, catchError, of, throwError } from 'rxjs';
import { ApiError } from './models';

/** The message of the ErrorResponse returned by the API, or a generic one. */
export function errorMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    const body = error.error as Partial<ApiError> | null;
    if (body?.message) {
      return body.message;
    }
    if (error.status === 0) {
      return 'The server cannot be reached. Is the backend running?';
    }
    return `${error.status} ${error.statusText}`;
  }
  return 'Unexpected error';
}

/**
 * A 404 becomes null, e.g. GET /api/rentals/2/payment for a rental that is not paid yet.
 * Other errors are passed on.
 */
export function nullIfNotFound<T>() {
  return (source: Observable<T>): Observable<T | null> =>
    source.pipe(
      catchError((error: unknown) =>
        error instanceof HttpErrorResponse && error.status === 404
          ? of(null)
          : throwError(() => error),
      ),
    );
}
