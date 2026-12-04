import { Component, HostListener, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';
import { Icon } from '../../shared/ui/icon';
import { Reveal } from '../../shared/ui/reveal';
import { MatIconModule } from '@angular/material/icon';
import { UserService } from '../../core/user/user.service';
import { map, timer } from 'rxjs';
import { AsyncPipe } from '@angular/common';

@Component({
  selector: 'app-landing',
  imports: [RouterLink, Icon, Reveal, MatIconModule, AsyncPipe
  ],
  templateUrl: './landing.html',
  styleUrl: './landing.scss',
})
export class Landing implements OnInit {
  protected auth = inject(AuthService);
  private userService = inject(UserService);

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

  onCountryChange(event: Event): void {
    this.userService.onCountryChange(event);
  }

  /** True after the user scrolls a little: the navbar becomes solid. */
  scrolled = signal(false);
  year = new Date().getFullYear();

  steps = [
    { n: '01', icon: 'Person', title: 'Create your account', text: 'Pick your role: shop as a client, or sell as a seller. It takes less than a minute.' },
    { n: '02', icon: 'storefront', title: 'Sellers list products', text: 'Add a name, a price, a description and photos. Edit or remove them whenever you like.' },
    { n: '03', icon: 'shopping_cart', title: 'Clients browse the catalog', text: 'Explore products from every seller and see who is behind each one.' },
  ];

  shopperPoints = [
    'Browse every product from independent sellers',
    'See the photos and who sells each item',
    'A free account, ready in under a minute',
  ];

  sellerPoints = [
    'Create, edit and delete your own products',
    'Upload product photos, up to 2 MB each',
    'Add a profile photo so buyers know you',
    'Only you can change your products',
  ];

  trust = [
    { icon: 'shield_lock', title: 'Protected passwords', text: 'Passwords are stored as salted hashes, never as readable text.' },
    { icon: 'password', title: 'Encrypted connections', text: 'All traffic between you and the platform goes over HTTPS.' },
    { icon: 'Barcode_Scanner', title: 'You own your catalog', text: 'Only the seller who created a product can edit or delete it.' },
    { icon: 'Cloud_Lock', title: 'Checked uploads', text: 'Every image is inspected on the server. Only real images up to 2 MB are accepted.' },
  ];

  ribbon = [
    { label: 'Headphones', img: 'assets/images/pr2.png' },
    { label: 'Plants', img: 'assets/images/plants.png' },
    { label: 'Sneakers', img: 'assets/images/sneakers.png' },
    { label: 'Cameras', img: 'assets/images/camera.png' },
    { label: 'Candles', img: 'assets/images/candle.png' },
    { label: 'Books', img: 'assets/images/book.png' },
    { label: 'Skincare', img: 'assets/images/s.png' },
    { label: 'Bags', img: 'assets/images/bags.png' },
    { label: 'Furniture', img: 'assets/images/furniture.png' },
    { label: 'Art', img: 'assets/images/art.png' },
  ];

  ngOnInit(): void {
    this.onScroll();
  }

  @HostListener('window:scroll')
  onScroll(): void {
    this.scrolled.set(window.scrollY > 12);
  }

  scrollTo(id: string, event: Event): void {
    event.preventDefault();
    document.getElementById(id)?.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }
}