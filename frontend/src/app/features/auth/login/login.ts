import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { GLOBAL_STATUSES, apiMessage } from '../../../core/http/api-error';

@Component({
    selector: 'app-login',
    imports: [ReactiveFormsModule, RouterLink, MatFormFieldModule, MatInputModule, MatButtonModule],
    templateUrl: './login.html',
})
export class Login {
    // Used to create and configure the login form
    private fb = inject(NonNullableFormBuilder);
    private auth = inject(AuthService);
    private router = inject(Router);
    // This creates a reactive form with two controls (It creates a form group: one object containing multiple form controls.)
    form = this.fb.group({
        email: ['', [Validators.required, Validators.email]],
        password: ['', Validators.required],
    });

    // Indicates whether the login request is currently running
    loading = signal(false);
    serverError = signal<string | null>(null);

    submit(): void {
        if (this.form.invalid) {
            this.form.markAllAsTouched();       // makes every mat-error appear
            return;
        }
        // waiting for the backend response
        this.loading.set(true);
        this.serverError.set(null);

        this.auth.login(this.form.getRawValue()).subscribe({
            next: () => this.router.navigateByUrl('/'),
            error: (err: HttpErrorResponse) => {
                this.loading.set(false);
                if (err.status === 401) this.serverError.set('Invalid email or password');
                else if (err.status === 429) this.serverError.set('Too many attempts. Please wait a minute and try again.');
                else if (!GLOBAL_STATUSES.includes(err.status)) this.serverError.set(apiMessage(err));
            },
        });
    }
}