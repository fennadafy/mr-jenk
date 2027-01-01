import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, CanActivateFn, provideRouter, Router, RouterStateSnapshot, UrlTree } from '@angular/router';
import { describe, expect, it, vi } from 'vitest';
import { AuthService } from '../auth/auth.service';
import { NotificationService } from '../notification/notification.service';
import { authGuard } from './auth.guard';
import { guestGuard } from './guest.guard';
import { roleGuard } from './role.guard';
import { sellerGuard } from './seller.guard';

function check(guard: CanActivateFn, role: string | null, requiredRole?: string) {
  TestBed.configureTestingModule({ providers: [
    provideRouter([]),
    { provide: AuthService, useValue: { role: () => role, isLoggedIn: () => role !== null } },
    { provide: NotificationService, useValue: { error: vi.fn() } },
  ] });
  const route = { data: { role: requiredRole } } as unknown as ActivatedRouteSnapshot;
  const result = TestBed.runInInjectionContext(() => guard(route, {} as RouterStateSnapshot));
  return result instanceof UrlTree ? TestBed.inject(Router).serializeUrl(result) : result;
}

describe('Route access', () => {
  it('redirects a signed-out profile visitor to the landing page', () => {
    expect(check(authGuard, null)).toBe('/');
  });
  it('allows a signed-in client to visit their profile', () => {
    expect(check(authGuard, 'CLIENT')).toBe(true);
  });
  it('redirects signed-in visitors away from the guest login page', () => {
    expect(check(guestGuard, 'CLIENT')).toBe('/home');
  });
  it('allows guests to open the login page', () => {
    expect(check(guestGuard, null)).toBe(true);
  });
  it.each([null, 'CLIENT'])('redirects a non-seller (%s) away from seller tools', role => {
    expect(check(sellerGuard, role)).toBe('/login');
  });
  it('lets sellers open seller tools', () => {
    expect(check(sellerGuard, 'SELLER')).toBe(true);
  });
  it('redirects a user with the wrong role', () => {
    expect(check(roleGuard, 'CLIENT', 'SELLER')).toBe('/');
  });
});
