import { HttpErrorResponse } from '@angular/common/http';

export const GLOBAL_STATUSES = [0, 401, 403];

export function apiMessage(err: HttpErrorResponse, fallback = 'Something went wrong. Please try again.'): string {
  const message = err.error?.message;
  return typeof message === 'string' ? message : fallback;
}