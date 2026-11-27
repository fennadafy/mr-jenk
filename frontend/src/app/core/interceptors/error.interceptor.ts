import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../auth/auth.service';
import { NotificationService } from '../notification/notification.service';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
    const auth = inject(AuthService);
    const notify = inject(NotificationService);
    return next(req).pipe(
        catchError((err: HttpErrorResponse) => {
            const isAuthCall = req.url.includes('/api/auth/');

            if (err.status === 0) {
                notify.error('Server unreachable. Check your connection and try again.');
            } else if (err.status === 401 && !isAuthCall) {
                auth.logout();                                   // clears the token and goes to /login
                notify.error('Your session has expired. Please sign in again.');
            } else if (err.status === 403) {
                notify.error('You do not have permission to do this.');
            }
            // everything else (400, 404, 409, 429, 5xx): the component decides what to show
            return throwError(() => err);
        })
    );
};