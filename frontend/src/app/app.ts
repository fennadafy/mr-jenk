import { Component, inject } from '@angular/core';
import { RouterOutlet, RouterLink } from '@angular/router';
// import { MainComponent } from './main.component';
import { MatButtonModule } from '@angular/material/button';
import { AuthService } from './core/auth/auth.service';

@Component({
  selector: 'app-root',
  imports: [
    RouterOutlet,
    MatButtonModule
  ],
  templateUrl: './app.html',
  styleUrl: './app.scss'
})

export class AppComponent {
  // protected readonly title = signal('frontend');
  protected auth = inject(AuthService);
}