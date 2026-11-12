import { Component, signal } from '@angular/core';
// import { RouterOutlet } from '@angular/router';
// import { MainComponent } from './main.component';
import { MainComponent } from './main-component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [ MainComponent],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class AppComponent {
  // protected readonly title = signal('frontend');
}