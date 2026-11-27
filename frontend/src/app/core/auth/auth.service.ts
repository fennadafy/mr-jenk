// core/auth/auth.service.ts
import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, map, tap } from 'rxjs';
import { environment } from '../../../environment/environment';
import { User } from '../user/user.model';
import { LoginRequest, LoginResponse, RegisterRequest } from './auth.models';

const TOKEN_KEY = 'buy01_token';

// tells TypeScript what shape of data your code expects after decoding the token.
interface JwtPayload { sub: string; role: string; email: string; exp: number; }

@Injectable({ providedIn: 'root' })
//manage the user's authentication state on the frontend.
// Angular creates the service
export class AuthService {
    private http = inject(HttpClient);
    private router = inject(Router);

    //It is the single source of truth
    private readonly _token = signal<string | null>(this.readStoredToken());

    readonly token = this._token.asReadonly();

    //The decoded token. It is null if the token is missing, broken or expired.
    readonly payload = computed(() => this.decode(this._token()));
    readonly isLoggedIn = computed(() => this.payload() !== null);

    // readonly isAuthenticated = computed(() => {
    //     const u = this._user();
    //     return !!u && (!u.exp || u.exp * 1000 > Date.now());
    // });
    // 'SELLER', 'CLIENT' or 'ADMIN' (the ROLE_ prefix is removed), or null. 
    readonly role = computed(() => this.payload()?.role.replace('ROLE_', '') ?? null);

    //send credentials(LoginRequest), receive && save the JWT
    login(request: LoginRequest): Observable<void> {
        return this.http.post<LoginResponse>(`${environment.apiUrl}/api/auth/login`, request).pipe(
            tap(response => this.setToken(response.token)),
            map(() => undefined),
        );
    }

    register(request: RegisterRequest): Observable<User> {
        return this.http.post<User>(`${environment.apiUrl}/api/auth/signup`, request);
    }
    //Clear the token and go to /login
    logout(): void {
        this.setToken(null);
        this.router.navigateByUrl('/login');
    }
    //save the JWT in localStorage
    private setToken(token: string | null): void {
        this._token.set(token);
        try {
            if (token) localStorage.setItem(TOKEN_KEY, token);
            else localStorage.removeItem(TOKEN_KEY);
        } catch { /* storage can be blocked: the app still works for this session */ }
    }

    private readStoredToken(): string | null {
        try {
            const token = localStorage.getItem(TOKEN_KEY);
            if (token && this.decode(token)) return token;
            console.log("lll");
            localStorage.removeItem(TOKEN_KEY);          // expired or broken: forget it
            this.router.navigateByUrl('/login');
        } catch { }
        return null;
    }

    private readonly _user = signal<JwtPayload | null>(this.decode(this._token()));
    readonly user = this._user.asReadonly();

    private decode(token: string | null): JwtPayload | null {
        if (!token) return null;
        try {
            const body = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
            const payload = JSON.parse(atob(body)) as JwtPayload;
            return payload.exp * 1000 > Date.now() ? payload : null;
        } catch {
            return null;
        }
    }
}