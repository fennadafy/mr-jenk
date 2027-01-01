import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { AuthService } from '../auth/auth.service';
import { NotificationService } from '../notification/notification.service';
import { authInterceptor } from './auth.interceptor';
import { errorInterceptor } from './error.interceptor';

describe('API requests', () => {
  let http: HttpTestingController;
  let client: HttpClient;
  const logout = vi.fn();
  const notifyError = vi.fn();

  beforeEach(() => {
    logout.mockClear();
    notifyError.mockClear();
    TestBed.configureTestingModule({ providers: [
      provideHttpClient(withInterceptors([authInterceptor, errorInterceptor])),
      provideHttpClientTesting(),
      { provide: AuthService, useValue: { token: () => 'example-session', logout } },
      { provide: NotificationService, useValue: { error: notifyError } },
    ] });
    http = TestBed.inject(HttpTestingController);
    client = TestBed.inject(HttpClient);
  });
  afterEach(() => http.verify());

  it.each([
    ['/api/users/me', 'Bearer example-session'],
    ['/api/auth/login', null],
    ['https://images.example.test/logo.png', null],
  ])('sets the expected authorization header for %s', async (url, expected) => {
    const response = firstValueFrom(client.get(url!));
    const request = http.expectOne(url!);
    expect(request.request.headers.get('Authorization')).toBe(expected);
    request.flush({});
    await response;
  });

  it.each([
    ['/api/users/me', 401, true, 'Your session has expired. Please sign in again.'],
    ['/api/auth/login', 401, false, null],
    ['/api/users/me', 403, false, 'You do not have permission to do this.'],
  ] as const)('handles %s returning %i', async (url, status, endsSession, message) => {
    const response = firstValueFrom(client.get(url));
    http.expectOne(url).flush({}, { status, statusText: 'Rejected' });
    await expect(response).rejects.toMatchObject({ status });
    expect(logout).toHaveBeenCalledTimes(endsSession ? 1 : 0);
    if (message) expect(notifyError).toHaveBeenCalledWith(message);
    else expect(notifyError).not.toHaveBeenCalled();
  });
});
