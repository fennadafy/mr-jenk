import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { FooterComponent } from './shared/components/footer/footer.component';
import { NavbarComponent } from './shared/components/navbar/navbar.component';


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
export class MainComponent { }