import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MatSnackBar } from '@angular/material/snack-bar';
import { provideRouter, Router } from '@angular/router';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { ProducrFormComponent } from './product-form.component';

describe('Seller product form', () => {
  let fixture: ComponentFixture<ProducrFormComponent>;
  let http: HttpTestingController;
  const lamp = { name: 'Desk lamp', description: 'Brass reading lamp', price: 45, quantity: 2 };
  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [
      provideHttpClient(), provideHttpClientTesting(), provideRouter([]),
      { provide: MatSnackBar, useValue: { open: vi.fn() } },
    ] });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(ProducrFormComponent);
  });
  afterEach(() => http.verify());

  it.each([{ price: 0 }, { quantity: 0 }, { name: '     ' }])(
    'prevents publishing invalid product values %o', invalid => {
      const form = fixture.componentInstance;
      form.newPrForm.setValue({ ...lamp, ...invalid });
      form.onCreate();
      expect(form.newPrForm.invalid).toBe(true);
      http.expectNone(req => req.method === 'POST');
    },
  );

  it('submits product details and the chosen image, then returns to the catalog', async () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    const form = fixture.componentInstance;
    form.newPrForm.setValue(lamp);
    form.selectedFiles = [new File(['image'], 'lamp.png', { type: 'image/png' })];
    form.onCreate();
    const request = http.expectOne({ method: 'POST', url: '/api/miapp/products/create' });
    const data: FormData = request.request.body;
    expect(JSON.parse(await (data.get('product') as Blob).text())).toEqual(lamp);
    expect((data.get('files') as File).name).toBe('lamp.png');
    request.flush({ data: { ...lamp, id: 'lamp-1', media: [] } });
    expect(navigate).toHaveBeenCalledWith(['/home']);
  });
});
