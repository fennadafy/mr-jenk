import { Location } from '@angular/common';
import { Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NavigationEnd, Router, RouterOutlet } from '@angular/router';
import { filter, map } from 'rxjs';
import { AuthService } from './core/auth/auth.service';

const FULL_SCREEN = ['/', '/login', '/register'];
const pathOf = (url: string) => url.split(/[?#]/)[0] || '/';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class AppComponent {
  protected auth = inject(AuthService);
  private router = inject(Router);

  private path = toSignal(
    this.router.events.pipe(
      filter((e): e is NavigationEnd => e instanceof NavigationEnd),
      map(e => pathOf(e.urlAfterRedirects)),
    ),
    { initialValue: pathOf(inject(Location).path()) },
  );

  protected fullScreen = computed(() => FULL_SCREEN.includes(this.path()));
}
