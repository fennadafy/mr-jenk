import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { AuthService } from '../../core/auth/auth.service';
import { NotificationService } from '../../core/notification/notification.service';
import { Profile } from './profile';

describe('Seller profile', () => {
  const seller = { id: 'u1', name: 'Nora', email: 'nora@example.test', role: 'SELLER', avatar: null };
  let http: HttpTestingController;
  let fixture: ComponentFixture<Profile>;
  const notifyError = vi.fn();

  beforeEach(() => {
    notifyError.mockClear();
    TestBed.configureTestingModule({ providers: [
      provideHttpClient(), provideHttpClientTesting(),
      { provide: AuthService, useValue: { role: () => 'SELLER' } },
      { provide: NotificationService, useValue: { success: vi.fn(), error: notifyError } },
    ] });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(Profile);
    fixture.detectChanges();
    http.expectOne({ method: 'GET', url: '/api/users/me' }).flush(seller);
    fixture.detectChanges();
  });
  afterEach(() => http.verify());

  it('saves a trimmed name and displays the updated profile', () => {
    fixture.componentInstance.form.controls.name.setValue('  Nora Ali  ');
    fixture.componentInstance.saveName();
    const request = http.expectOne({ method: 'PUT', url: '/api/users/me' });
    expect(request.request.body).toEqual({ name: 'Nora Ali' });
    request.flush({ ...seller, name: 'Nora Ali' });
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('h2')?.textContent).toContain('Nora Ali');
  });

  it('leaves an all-space name unsaved', () => {
    fixture.componentInstance.form.controls.name.setValue('   ');
    fixture.componentInstance.saveName();
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Name is required');
    http.expectNone(req => req.method === 'PUT');
  });

  it.each([
    [new File(['hello'], 'note.txt', { type: 'text/plain' }), 'Please choose an image file.'],
    [new File([new Uint8Array(2 * 1024 * 1024 + 1)], 'large.png', { type: 'image/png' }), 'The image must be 2 MB or smaller.'],
  ] as const)('rejects an invalid avatar before upload: %s', (file, message) => {
    const input = fixture.nativeElement.querySelector('input[type=file]');
    Object.defineProperty(input, 'files', { value: [file] });
    input.dispatchEvent(new Event('change'));
    fixture.componentInstance.uploadAvatar();
    expect(notifyError).toHaveBeenCalledWith(message);
    http.expectNone('/api/users/me/avatar');
    expect(fixture.componentInstance.selectedFile()).toBeNull();
  });
});
