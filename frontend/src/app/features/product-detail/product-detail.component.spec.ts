import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { MatSnackBar } from '@angular/material/snack-bar';
import { provideRouter, Router } from '@angular/router';
import { Subject } from 'rxjs';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { PrDetailComponent } from './product-detail.component';

describe('Delete product confirmation', () => {
  let http: HttpTestingController;
  let page: PrDetailComponent;
  let action: Subject<void>;
  beforeEach(() => {
    action = new Subject<void>();
    TestBed.configureTestingModule({ providers: [
      provideRouter([]), provideHttpClient(), provideHttpClientTesting(),
      { provide: MatSnackBar, useValue: {
        openFromComponent: () => ({ onAction: () => action.asObservable() }),
        open: vi.fn(),
      } },
    ] });
    http = TestBed.inject(HttpTestingController);
    page = TestBed.createComponent(PrDetailComponent).componentInstance;
    page.product.set({ id: 'p1', name: 'Desk lamp', price: 40, quantity: 1, description: '',
      ownerId: 's1', ownerName: 'Nora', ownerEmail: 'nora@example.test', ownerAvatar: null, media: [] });
  });
  afterEach(() => http.verify());

  it('keeps the product when the confirmation closes without an action', () => {
    page.deleteProduct();
    action.complete();
    http.expectNone(req => req.method === 'DELETE');
  });

  it('deletes the selected product only after confirmation, then opens the catalog', () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    page.deleteProduct();
    http.expectNone(req => req.method === 'DELETE');
    action.next();
    const request = http.expectOne({ method: 'DELETE', url: '/api/miapp/products/p1' });
    expect(navigate).not.toHaveBeenCalled();
    request.flush({ data: null });
    expect(navigate).toHaveBeenCalledWith(['/home']);
  });
});
