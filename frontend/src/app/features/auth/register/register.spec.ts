import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { NotificationService } from '../../../core/notification/notification.service';
import { Register } from './register';

describe('Registration', () => {
  let fixture: ComponentFixture<Register>;
  let http: HttpTestingController;
  const seller = { name: 'Rania', email: 'rania@example.test', password: 'example-password', role: 'SELLER' } as const;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [
      provideRouter([]), provideHttpClient(), provideHttpClientTesting(),
      { provide: NotificationService, useValue: { success: vi.fn() } },
    ] });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(Register);
    fixture.detectChanges();
  });
  afterEach(() => http.verify());

  it('rejects a short password before sending the registration', () => {
    fixture.componentInstance.form.setValue({ ...seller, password: '1234567' });
    fixture.componentInstance.submit();
    fixture.detectChanges();
    expect(fixture.componentInstance.form.controls.password.hasError('minlength')).toBe(true);
    http.expectNone('/api/auth/signup');
  });

  it('submits the selected seller role and opens login on success', () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);
    fixture.componentInstance.form.setValue(seller);
    fixture.componentInstance.submit();
    const request = http.expectOne({ method: 'POST', url: '/api/auth/signup' });
    expect(request.request.body).toEqual(seller);
    request.flush({ id: 'u1', name: seller.name, email: seller.email, role: seller.role, avatar: null });
    expect(navigate).toHaveBeenCalledWith('/login');
  });

  it('shows the email conflict on the registration form', () => {
    fixture.componentInstance.form.setValue(seller);
    fixture.componentInstance.submit();
    http.expectOne('/api/auth/signup').flush({}, { status: 409, statusText: 'Conflict' });
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('This email is already registered.');
  });
});
