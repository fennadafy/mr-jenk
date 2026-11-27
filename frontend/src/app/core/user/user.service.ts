// core/user/user.service.ts
import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environment/environment';
import { User } from './user.model';

export type Role = 'CLIENT' | 'SELLER' | 'ADMIN';

export interface UserResponse {
  id: string;
  name: string;
  email: string;
  role: Role;
  avatar: string | null;
}

@Injectable({ providedIn: 'root' })
export class UserService {
  private http = inject(HttpClient);
  private base = `${environment.apiUrl}/api/users`;
  // private readonly base = `${environment.apiUrl}/user-service/api/users`;

  getById(userId: string): Observable<UserResponse> {
    return this.http.get<UserResponse>(`${this.base}/${userId}`);
  }

  private _currency = signal({ code: 'MAD', sym: 'DH' });

  currency = this._currency.asReadonly();

  onCountryChange(event: Event): void {
    const country = (event.target as HTMLSelectElement).value;
    const currencies: Record<string, { code: string, sym: string }> = {
      MA: { code: 'MAD', sym: 'DH' },
      US: { code: 'USD', sym: '$' },
      FR: { code: 'EUR', sym: '€' },
    };

    this._currency.set(currencies[country] ?? currencies['MAD']);
  }
  getMe(): Observable<User> {
    return this.http.get<User>(`${this.base}/me`);
  }

  updateMe(name: string): Observable<User> {
    return this.http.put<User>(`${this.base}/me`, { name });
  }

  uploadAvatar(file: File): Observable<User> {
    const form = new FormData();
    form.append('file', file);
    return this.http.post<User>(`${this.base}/me/avatar`, form);
  }
}