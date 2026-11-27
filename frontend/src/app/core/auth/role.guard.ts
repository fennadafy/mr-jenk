// core/auth/role.guard.ts
import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { NotificationService } from '../notification/notification.service';
import { AuthService } from './auth.service';

export const roleGuard: CanActivateFn = route => {
    console.log("route", route);
  const auth = inject(AuthService);
  const router = inject(Router);
  const required = route.data['role'] as string | undefined;

  if (!auth.isLoggedIn()) {
    return router.createUrlTree(['/login']);
  }
  if (required && auth.role() !== required) {
    inject(NotificationService).error('You do not have access to this page.');
    return router.createUrlTree(['/']);
  }
  return true;
};