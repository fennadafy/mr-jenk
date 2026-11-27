import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environment/environment';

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
    private readonly base = `${environment.apiUrl}/user-service/api/users`;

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
}