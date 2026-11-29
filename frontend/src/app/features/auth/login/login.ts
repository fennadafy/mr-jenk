import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { GLOBAL_STATUSES, apiMessage } from '../../../core/http/api-error';
import { Icon } from '../../../shared/ui/icon';
import { AuthAside } from '../auth-aside/auth-aside';

@Component({
    selector: 'app-login',
    imports: [ReactiveFormsModule, RouterLink, Icon, AuthAside],
    templateUrl: './login.html',
    styleUrl: '../auth.scss',
})
export class Login {
    private fb = inject(NonNullableFormBuilder);
    private auth = inject(AuthService);
    private router = inject(Router);

    form = this.fb.group({
        email: ['', [Validators.required, Validators.email]],
        password: ['', Validators.required],
    });

    loading = signal(false);
    showPassword = signal(false);
    serverError = signal<{ title: string; hint: string } | null>(null);

    /** The message for a field, shown only after the user touched it. */
    error(name: 'email' | 'password'): string | null {
        const control = this.form.controls[name];
        if (!(control.touched && control.invalid)) return null;
        if (control.hasError('required')) return name === 'email' ? 'Email is required' : 'Password is required';
        if (control.hasError('email')) return 'Enter a valid email address';
        return null;
    }

    submit(): void {
        if (this.form.invalid) {
            this.form.markAllAsTouched();
            return;
        }
        this.loading.set(true);
        this.serverError.set(null);

        this.auth.login(this.form.getRawValue()).subscribe({
            next: () => this.router.navigateByUrl('/home'),
            error: (err: HttpErrorResponse) => {
                this.loading.set(false);
                if (err.status === 401) {
                    this.serverError.set({ title: 'Invalid email or password.', hint: 'Check your details and try again.' });
                } else if (err.status === 429) {
                    this.serverError.set({ title: 'Too many attempts.', hint: 'Please wait a minute and try again.' });
                } else if (!GLOBAL_STATUSES.includes(err.status)) {
                    this.serverError.set({ title: apiMessage(err), hint: 'Please try again.' });
                }
            },
        });
    }
}