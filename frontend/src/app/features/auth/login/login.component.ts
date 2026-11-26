import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { AuthService } from '../../../core/auth/auth.service';
import { MatSnackBar } from '@angular/material/snack-bar';

@Component({
  standalone: true,
  selector: 'app-login',
  imports: [FormsModule],
  templateUrl: "login.component.html"
})

export class LoginComponent {
  private auth = inject(AuthService);
  private router = inject(Router);
  public snack = inject(MatSnackBar);

  email = '';
  password = '';

  submit() {
    this.auth.login(this.email, this.password).subscribe({
      next: () => {
        // this.router.navigate(['/home']);
        this.router.navigate(['/']);

      },
      error: (err: HttpErrorResponse) => {
        console.log("ERROR -=> ", JSON.stringify(err.error, null, 2));
        this.snack.open(JSON.stringify(err.error, null, 2), 'Close', { duration: 10000 });
      }
    });
  }


}