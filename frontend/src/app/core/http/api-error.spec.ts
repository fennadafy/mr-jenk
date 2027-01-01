import { HttpErrorResponse } from '@angular/common/http';
import { describe, expect, it } from 'vitest';
import { apiMessage } from './api-error';

describe('apiMessage', () => {
  it('shows the message returned by the server', () => {
    const error = new HttpErrorResponse({
      error: { message: 'Product not found' },
    });

    expect(apiMessage(error)).toBe('Product not found');
  });

  it('shows a fallback when the server sends no message', () => {
    const error = new HttpErrorResponse({ status: 503 });

    expect(apiMessage(error, 'Try again later')).toBe('Try again later');
  });
});