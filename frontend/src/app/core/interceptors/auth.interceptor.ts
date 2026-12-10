import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthService } from '../auth/auth.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const token = inject(AuthService).token();

  const isOurApi =
    req.url.startsWith('/api/') ||
    req.url.startsWith('/product-service/') ||
    req.url.startsWith('/media-service/');

  const isAuthCall = req.url.includes('/api/auth/');

  if (!token || !isOurApi || isAuthCall) {
    return next(req);
  }

  return next(req.clone({
    setHeaders: {
      Authorization: `Bearer ${token}`
    }
  }));
};