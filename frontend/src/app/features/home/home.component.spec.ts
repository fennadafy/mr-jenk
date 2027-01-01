import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HomeComponent } from './home.component';

describe('Product catalog', () => {
  let fixture: ComponentFixture<HomeComponent>;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [
      provideRouter([]), provideHttpClient(), provideHttpClientTesting(),
    ] });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(HomeComponent);
    fixture.detectChanges();
  });
  afterEach(() => http.verify());

  function servePage(page: number, products: object[], hasNext: boolean) {
    const request = http.expectOne(req => req.method === 'GET'
      && req.url === '/api/miapp/products' && req.params.get('page') === String(page));
    expect(request.request.params.get('size')).toBe('12');
    request.flush({ data: { products, page, size: 12, hasNext } });
    fixture.detectChanges();
  }

  it('replaces the loading indicator with the empty catalog message', () => {
    expect(fixture.nativeElement.querySelector('[role=status]')).toBeTruthy();
    servePage(0, [], false);
    expect(fixture.nativeElement.querySelector('[role=status]')).toBeNull();
    expect(fixture.nativeElement.textContent).toContain('No pieces yet');
  });

  it('loads the next page and disables Next on the last page', () => {
    const product = { id: 'p1', name: 'Desk lamp', price: 50, quantity: 2, media: [], ownerId: 's1' };
    servePage(0, [product], true);
    const page: HTMLElement = fixture.nativeElement;
    expect(page.textContent).toContain('Desk lamp');
    const buttons = () => page.querySelectorAll<HTMLButtonElement>('nav[aria-label=Pagination] button');
    expect(buttons()[0].disabled).toBe(true);
    buttons()[1].click();
    servePage(1, [{ ...product, id: 'p2', name: 'Chair' }], false);
    expect(page.textContent).toContain('Chair');
    expect(page.textContent).not.toContain('Desk lamp');
    expect(buttons()[1].disabled).toBe(true);
  });
});
