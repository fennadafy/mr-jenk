import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { AuthService } from '../../core/auth/auth.service';
import { GLOBAL_STATUSES, apiMessage } from '../../core/http/api-error';
import { NotificationService } from '../../core/notification/notification.service';
import { User } from '../../core/user/user.model';
import { UserService } from '../../core/user/user.service';

const MAX_AVATAR_BYTES = 2 * 1024 * 1024;
const ROLE_LABELS: Record<string, string> = { CLIENT: 'Client', SELLER: 'Seller', ADMIN: 'Administrator' };

@Component({
  selector: 'app-profile',
  imports: [ReactiveFormsModule],
  templateUrl: './profile.html',
  styleUrl: './profile.scss',
})
export class Profile implements OnInit {
  // ask Angular to provide the dependencies
  private auth = inject(AuthService);
  private users = inject(UserService);
  private notify = inject(NotificationService);
  private fb = inject(NonNullableFormBuilder);

  user = signal<User | null>(null);
  loading = signal(true);
  saving = signal(false);
  uploading = signal(false);
  selectedFile = signal<File | null>(null);
  preview = signal<string | null>(null);
  avatarBroken = signal(false);

  form = this.fb.group({
    name: ['', [Validators.required, Validators.pattern(/\S/), Validators.maxLength(100)]],
  });


  canUpload = this.auth.role() === 'SELLER';

  roleLabel = ROLE_LABELS[this.user()?.role ?? ''] ?? '';

  avatarSrc = computed(() => this.preview() ?? this.user()?.avatar ?? null);
  showImage = computed(() => !!this.avatarSrc() && (!this.avatarBroken() || !!this.preview()));

  initials = computed(() => {
    const parts = (this.user()?.name ?? '').trim().split(/\s+/).filter(Boolean);
    const letters = parts.length > 1
      ? parts[0][0] + parts[parts.length - 1][0]
      : (parts[0]?.slice(0, 2) ?? '?');
    return letters.toUpperCase();
  });

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    // this.loadError.set(false);
    this.users.getMe().subscribe({
      next: user => {
        console.log("user------", user);
        
        this.user.set(user);
        this.form.reset({ name: user.name });
        this.loading.set(false);
      },
      error: (err: HttpErrorResponse) => {
        this.loading.set(false);
        // this.loadError.set(true);
        if (!GLOBAL_STATUSES.includes(err.status)) this.notify.error(apiMessage(err));
      },
    });
  }

  // ---------- name ----------
  nameError(): string | null {
    const control = this.form.controls.name;
    if (!(control.touched && control.invalid)) return null;
    if (control.hasError('required') || control.hasError('pattern')) return 'Name is required';
    if (control.hasError('maxlength')) return 'Name is too long (100 characters at most)';
    return control.getError('server') ?? null;
  } 

  resetName(): void {
    this.form.reset({ name: this.user()?.name ?? '' });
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
        this.form.reset({ name: user.name });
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

  // ---------- avatar ----------
  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;     // element (file input)
    const file = input.files?.[0];
    if (file) this.pick(file);
  }



  // Quick checks  
  private pick(file: File): void {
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

  cancelSelection(): void {
    this.selectedFile.set(null);
    this.preview.set(null);
  }

  onImageError(): void {
    if (!this.preview()) this.avatarBroken.set(true);  // fall back to the initials
  }

  uploadAvatar(): void {
    const file = this.selectedFile();
    if (!file) return;

    this.uploading.set(true);
    this.users.uploadAvatar(file).subscribe({
      next: user => {
        this.user.set(user);
        this.avatarBroken.set(false);
        this.cancelSelection();                        // now the saved avatar is shown
        this.uploading.set(false);
        this.notify.success('Photo updated');
      },
      error: (err: HttpErrorResponse) => {  
        this.uploading.set(false);
        if (!GLOBAL_STATUSES.includes(err.status)) this.notify.error(apiMessage(err));
      },
    });
  }
}
