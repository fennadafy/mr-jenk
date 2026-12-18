import { Component, HostListener, signal, OnInit, inject } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatMenuModule } from '@angular/material/menu';
import { UserResponse, UserService } from '../../../core/user/user.service';
import { AuthService } from '../../../core/auth/auth.service';
import { timer } from 'rxjs/internal/observable/timer';
import { map } from 'rxjs/internal/operators/map';
import { AsyncPipe } from '@angular/common';


@Component({
    selector: 'app-navbar',
    standalone: true,
    imports: [
        RouterLink,
        MatToolbarModule,
        MatIconModule,
        MatButtonModule,
        MatMenuModule,
        AsyncPipe, RouterLinkActive
    ],
    templateUrl: './navbar.component.html',
    styleUrl: './navbar.component.scss'
})

export class NavbarComponent {
    auth = inject(AuthService);
    private userService = inject(UserService);

    openMenu = false;
    profile = signal<UserResponse | null>(null);
    profileError = signal<string | null>(null);

    sentences: string[] = [
        '✦ GOOD FINDS. NEW STORIES.',
        'Ꝏ DISCOVER MORE THAN YOU EXPECT',
        '✦ YOUR NEXT FAVORITE IS WAITING',
        'Ꝏ BUY WHAT YOU LOVE. SELL WHAT YOU DON’T.',
        '✦ ONE MARKETPLACE. ENDLESS POSSIBILITIES.'
    ];

    currentSentence$ = timer(0, 2000).pipe(
        map(tick => this.sentences[tick % this.sentences.length])
    )

    isloggedIn() {
        return this.auth.isLoggedIn();
    }

    onCountryChange(event: Event): void {
        // this.loadProfile();
        this.userService.onCountryChange(event);
    }


    // ngOnInit(): void {
    //     // this.loadProfile();
    // }

    toggleMenu(): void {
        this.openMenu = !this.openMenu;
        document.body.style.overflow = this.openMenu ? 'hidden' : '';
    }

    closeMenu(): void {
        this.openMenu = false;
        document.body.style.overflow = '';
    }

    @HostListener('document:keydown.escape')
    onEscape(): void {
        this.closeMenu();
    }

}