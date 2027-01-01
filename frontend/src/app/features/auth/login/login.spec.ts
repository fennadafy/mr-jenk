import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { Login } from './login';

describe('Login', () => {
  let fixture: ComponentFixture<Login>;
  let http: HttpTestingController;
  let page: HTMLElement;
  const credentials = { email: 'seller@example.test', password: 'example-password' };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    fixture = TestBed.createComponent(Login);
    http = TestBed.inject(HttpTestingController);
    page = fixture.nativeElement;
    fixture.detectChanges();
  });

  afterEach(() => {
    localStorage.removeItem('buy01_token');
    http.verify();
  });

  function submit() {
    page.querySelector('form')!.dispatchEvent(new Event('submit', { cancelable: true }));
    fixture.detectChanges();
  }

  it('shows required fields and sends no request for an empty form', () => {
    submit();
    expect(page.textContent).toContain('Email is required');
    expect(page.textContent).toContain('Password is required');
    http.expectNone('/api/auth/login');
  });

  it('saves the session and opens the catalog after successful login', () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);
    fixture.componentInstance.form.setValue(credentials);
    submit();
    const request = http.expectOne({ method: 'POST', url: '/api/auth/login' });
    expect(request.request.body).toEqual(credentials);
    request.flush({ token: 'example-session', tokenType: 'Bearer', expiresIn: 3600 });
    expect(localStorage.getItem('buy01_token')).toBe('example-session');
    expect(navigate).toHaveBeenCalledWith('/home');
  });

  it.each([[401, 'Invalid email or password.'], [429, 'Too many attempts.']] as const)(
    'lets the user retry after HTTP %i', (status, message) => {
      fixture.componentInstance.form.setValue(credentials);
      submit();
      http.expectOne('/api/auth/login').flush({}, { status, statusText: 'Rejected' });
      fixture.detectChanges();
      expect(page.querySelector('[role=alert]')?.textContent).toContain(message);
      expect(page.querySelector<HTMLButtonElement>('button[type=submit]')!.disabled).toBe(false);
    },
  );
});
