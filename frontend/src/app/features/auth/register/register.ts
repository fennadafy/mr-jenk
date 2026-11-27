// features/auth/register/register.ts
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatRadioModule } from '@angular/material/radio';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { GLOBAL_STATUSES, apiMessage } from '../../../core/http/api-error';
import { NotificationService } from '../../../core/notification/notification.service';

@Component({
  selector: 'app-register',
  imports: [ReactiveFormsModule, RouterLink, MatFormFieldModule, MatInputModule, MatButtonModule, MatRadioModule],
  templateUrl: './register.html',
})
export class Register {
  private fb = inject(NonNullableFormBuilder);
  private auth = inject(AuthService);
  private router = inject(Router);
  private notify = inject(NotificationService);

  form = this.fb.group({
    name: ['', [Validators.required, Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(254)]],
    password: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]],
    role: ['CLIENT' as 'CLIENT' | 'SELLER', Validators.required],
  });

  loading = signal(false);
  serverError = signal<string | null>(null);

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.loading.set(true);
    this.serverError.set(null);

    this.auth.register(this.form.getRawValue()).subscribe({
      next: () => {
        this.notify.success('Account created. You can sign in now.');
        this.router.navigateByUrl('/login');
      },
      error: (err: HttpErrorResponse) => {
        this.loading.set(false);
        console.log("-----",err);
        
        if (err.status === 409) {
          this.setFieldError('email', 'This email is already used');
        } else if (err.status === 400 && err.error?.fields) {
          Object.entries<string>(err.error.fields).forEach(([field, message]) => this.setFieldError(field, message));
        } else if (err.status === 429) {
          this.serverError.set('Too many attempts. Please wait a minute and try again.');
        } else if (!GLOBAL_STATUSES.includes(err.status)) {
          this.serverError.set(apiMessage(err));
        }
      },
    });
  }

  /** Put a server message on a control. It disappears when the user edits the value. */
  private setFieldError(field: string, message: string): void {
    const control = this.form.get(field);
    control?.setErrors({ server: message });
    control?.markAsTouched();
  }
}