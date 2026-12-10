// auth-aside.ts
import { Component, input } from '@angular/core';

@Component({
  selector: 'app-auth-aside',
  // imports: [RouterLink],
  templateUrl: './auth-aside.html',
  styleUrl: './auth-aside.scss',
})
export class AuthAside {
  line1 = input('');
  prefix = input('');
  accent = input('');
  suffix = input('');
  description = input('');
}