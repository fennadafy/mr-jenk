// features/profile/profile.ts
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { environment } from '../../../environment/environment';
import { AuthService } from '../../core/auth/auth.service';
import { GLOBAL_STATUSES, apiMessage } from '../../core/http/api-error';
import { NotificationService } from '../../core/notification/notification.service';
import { User } from '../../core/user/user.model';
import { UserService } from '../../core/user/user.service';

const MAX_AVATAR_BYTES = 2 * 1024 * 1024;

@Component({
  selector: 'app-profile',
  imports: [ReactiveFormsModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  templateUrl: './profile.html',
})
export class Profile implements OnInit {
  protected auth = inject(AuthService);
  private users = inject(UserService);
  private notify = inject(NotificationService);
  private fb = inject(NonNullableFormBuilder);

  user = signal<User | null>(null);
  loading = signal(true);
  saving = signal(false);
  uploading = signal(false);
  selectedFile = signal<File | null>(null);
  preview = signal<string | null>(null);

  form = this.fb.group({
    name: ['', [Validators.required, Validators.maxLength(100)]],
  });

  // The preview of a chosen file, or else the saved avatar. 
  avatarSrc = computed(() => {
    const saved = this.user()?.avatar;
    return this.preview() ?? (saved ? environment.apiUrl + saved : null);
  });

  ngOnInit(): void {
    this.users.getMe().subscribe({
      next: user => {
        this.user.set(user);
        this.form.patchValue({ name: user.name });
        this.loading.set(false);
      },
      error: (err: HttpErrorResponse) => {
        this.loading.set(false);
        if (!GLOBAL_STATUSES.includes(err.status)) this.notify.error(apiMessage(err));
      },
    });
  }

  saveName(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    this.users.updateMe(this.form.getRawValue().name.trim()).subscribe({
      next: user => {
        this.user.set(user);
        this.form.markAsPristine();
        this.saving.set(false);
        this.notify.success('Profile saved');
      },
      error: (err: HttpErrorResponse) => {
        this.saving.set(false);
        const nameError = err.error?.fields?.name;
        if (err.status === 400 && nameError) {
          this.form.controls.name.setErrors({ server: nameError });
          this.form.controls.name.markAsTouched();
        } else if (!GLOBAL_STATUSES.includes(err.status)) {
          this.notify.error(apiMessage(err));
        }
      },
    });
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    input.value = '';                                // lets the user pick the same file again
    if (!file) return;

    // Quick checks for a better experience. Media-service checks the real bytes again.
    if (!file.type.startsWith('image/')) {
      this.notify.error('Please choose an image file.');
      return;
    }
    if (file.size > MAX_AVATAR_BYTES) {
      this.notify.error('The image must be 2 MB or smaller.');
      return;
    }

    this.selectedFile.set(file);
    const reader = new FileReader();
    reader.onload = () => this.preview.set(reader.result as string);
    reader.readAsDataURL(file);
  }

  uploadAvatar(): void {
    const file = this.selectedFile();
    if (!file) return;

    this.uploading.set(true);
    this.users.uploadAvatar(file).subscribe({
      next: user => {
        this.user.set(user);
        this.selectedFile.set(null);
        this.preview.set(null);                      // now the saved avatar is shown
        this.uploading.set(false);
        this.notify.success('Avatar updated');
      },
      error: (err: HttpErrorResponse) => {
        this.uploading.set(false);
        if (!GLOBAL_STATUSES.includes(err.status)) this.notify.error(apiMessage(err));   // 400 or 502 text from the API
      },
    });
  }
}