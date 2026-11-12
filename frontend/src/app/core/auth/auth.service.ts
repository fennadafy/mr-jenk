import { Injectable, signal, computed } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { tap } from 'rxjs';
import { jwtDecode } from 'jwt-decode';
import { environment } from '../../../environment/environment';
import { AuthResponse, DecodedUser } from './auth.model';

const TOKEN_KEY = 'auth_token';

@Injectable({ providedIn: 'root' })
export class AuthService {
    private readonly _token = signal<string | null>(localStorage.getItem(TOKEN_KEY));
    private readonly _user = signal<DecodedUser | null>(this.decode(this._token()));

    readonly token = this._token.asReadonly();
    readonly user = this._user.asReadonly();

    readonly isAuthenticated = computed(() => {
        const u = this._user();
        return !!u && (!u.exp || u.exp * 1000 > Date.now());
    });

    constructor(private http: HttpClient, private router: Router) { }

    login(email: string, password: string) {
        return this.http.post<AuthResponse>(
            `${environment.apiUrl}/user-service/auth/login`, { email, password }
        ).pipe(
            tap(res => {
                localStorage.setItem(TOKEN_KEY, res.token);
                this._token.set(res.token);
                this._user.set(this.decode(res.token));
            })
        );
    }

    logout() {
        localStorage.removeItem(TOKEN_KEY);
        this._token.set(null);
        this._user.set(null);
        this.router.navigate(['/login']);
    }

    private decode(token: string | null): DecodedUser | null {
        if (!token) return null;
        try {
            const decoded = jwtDecode<DecodedUser>(token);
            return {
                ...decoded,
                userID: decoded.sub
            };
        } catch { return null; }
    }
}