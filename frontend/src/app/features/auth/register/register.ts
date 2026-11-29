import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { GLOBAL_STATUSES, apiMessage } from '../../../core/http/api-error';
import { NotificationService } from '../../../core/notification/notification.service';
import { Icon } from '../../../shared/ui/icon';
import { AuthAside } from '../auth-aside/auth-aside';

@Component({
  selector: 'app-register',
  imports: [ReactiveFormsModule, RouterLink, Icon, AuthAside],
  templateUrl: './register.html',
  styleUrl: '../auth.scss',
})
export class Register {
  private fb = inject(NonNullableFormBuilder);
  private auth = inject(AuthService);
  private router = inject(Router);
  private notify = inject(NotificationService);

  form = this.fb.group({
    name: ['', [Validators.required, Validators.pattern(/\S/), Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(254)]],
    password: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]],
    role: ['CLIENT' as 'CLIENT' | 'SELLER', Validators.required],
  });

  loading = signal(false);
  showPassword = signal(false);
  serverError = signal<string | null>(null);

  private password = toSignal(this.form.controls.password.valueChanges, { initialValue: '' });

  /** Only advice for the user. The real rule (8 to 72 characters) is checked by the server. */
  strength = computed(() => {
    const p = this.password();
    if (!p) return { level: 0, label: 'At least 8 characters' };
    if (p.length < 8) return { level: 1, label: 'Too short · at least 8 characters' };
    let level = 2;
    if (/[a-z]/.test(p) && /[A-Z]/.test(p) && /\d/.test(p)) level++;
    if (/[^A-Za-z0-9]/.test(p) || p.length >= 12) level++;
    return { level, label: ['', '', 'Fair · mix letters, numbers and symbols', 'Good', 'Strong'][level] };
  });

  error(name: 'name' | 'email' | 'password'): string | null {
    const control = this.form.controls[name];
    if (!(control.touched && control.invalid)) return null;
    if (control.hasError('server')) return control.getError('server');
    if (control.hasError('required') || control.hasError('pattern')) {
      return { name: 'Name is required', email: 'Email is required', password: 'Password is required' }[name];
    }
    if (control.hasError('email')) return 'Enter a valid email address';
    if (control.hasError('minlength')) return 'At least 8 characters';
    if (control.hasError('maxlength')) return name === 'password' ? 'At most 72 characters' : 'This is too long';
    return null;
  }

  invalid(name: 'name' | 'email' | 'password'): boolean {
    const control = this.form.controls[name];
    return control.touched && control.invalid;
  }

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
        if (err.status === 409) {
          this.setFieldError('email', { taken: true });
        } else if (err.status === 400 && err.error?.fields) {
          Object.entries<string>(err.error.fields).forEach(([field, message]) => this.setFieldError(field, { server: message }));
        } else if (err.status === 429) {
          this.serverError.set('Too many attempts. Please wait a minute and try again.');
        } else if (!GLOBAL_STATUSES.includes(err.status)) {
          this.serverError.set(apiMessage(err));
        }
      },
    });
  }

  /** The error disappears by itself when the user edits the field. */
  private setFieldError(field: string, errors: Record<string, unknown>): void {
    const control = this.form.get(field);
    control?.setErrors(errors);
    control?.markAsTouched();
  }
}