import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { catchError, throwError } from 'rxjs';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
    const snack = inject(MatSnackBar);

    return next(req).pipe(
        catchError((err: HttpErrorResponse) => {
            if (err.status === 401) {
                snack.open('Token missing or expired — paste a fresh one in localStorage', 'Close', { duration: 6000 });
            } else {
                const msg = err.error?.message ?? err.message ?? 'Unexpected error';
                snack.open(msg, 'Close', { duration: 4000 });
            }
            return throwError(() => err);
        })
    );
};