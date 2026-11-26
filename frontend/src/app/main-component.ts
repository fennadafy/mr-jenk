import { Component, inject } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { FooterComponent } from './shared/components/footer/footer.component';
import { NavbarComponent } from './shared/components/navbar/navbar.component';
import { AuthService } from './core/auth/auth.service';

@Component({
    selector: 'app-main',
    standalone: true,
    imports: [
        RouterOutlet,
        NavbarComponent,
        FooterComponent
    ],
    templateUrl: './main-component.html',
    styleUrl: './main-compopnent.scss'
})
export class MainComponent {
    readonly auth = inject(AuthService);

}