// import { HttpInterceptorFn } from '@angular/common/http';
// import { inject } from '@angular/core';
// import { environment } from '../../../environment/environment';
// import { AuthService } from '../auth/auth.service';

// // It adds Authorization: Bearer ... to API requests.
// export const authInterceptor: HttpInterceptorFn = (req, next) => {
//   const token = inject(AuthService).token();
//   // the token must never go to another site for secure send token to another site
//   // update in merge
//   const isOurApi = req.url.startsWith(`${environment.apiUrl}/api/`);
//   const isAuthCall = req.url.includes('/api/auth/');

//   if (!token || !isOurApi || isAuthCall) {
//     return next(req);
//   }
//   return next(req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }));
// };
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