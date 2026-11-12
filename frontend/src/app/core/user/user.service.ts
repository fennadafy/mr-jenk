import { Injectable, inject } from '@angular/core';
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

    selectedCountry = 'MA';

    onCountryChange(event: Event): void {
        const select = event.target as HTMLSelectElement;
        this.selectedCountry = select.value;
    }
}