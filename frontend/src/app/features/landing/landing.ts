import { Component, HostListener, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';
import { Icon } from '../../shared/ui/icon';
import { Reveal } from '../../shared/ui/reveal';

@Component({
  selector: 'app-landing',
  imports: [RouterLink, Icon, Reveal],
  templateUrl: './landing.html',
  styleUrl: './landing.scss',
})
export class Landing implements OnInit {
  protected auth = inject(AuthService);

  /** True after the user scrolls a little: the navbar becomes solid. */
  scrolled = signal(false);
  year = new Date().getFullYear();

  steps = [
    { n: '01', icon: '👤', title: 'Create your account', text: 'Pick your role: shop as a client, or sell as a seller. It takes less than a minute.' },
    { n: '02', icon: '🏪', title: 'Sellers list products', text: 'Add a name, a price, a description and photos. Edit or remove them whenever you like.' },
    { n: '03', icon: '🛍️', title: 'Clients browse the catalog', text: 'Explore products from every seller and see who is behind each one.' },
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
    { icon: '🔐', title: 'Protected passwords', text: 'Passwords are stored as salted hashes, never as readable text.' },
    { icon: '🔒', title: 'Encrypted connections', text: 'All traffic between you and the platform goes over HTTPS.' },
    { icon: '🧾', title: 'You own your catalog', text: 'Only the seller who created a product can edit or delete it.' },
    { icon: '🖼️', title: 'Checked uploads', text: 'Every image is inspected on the server. Only real images up to 2 MB are accepted.' },
  ];

  ribbon = ['🎧 Headphones', '🪴 Plants', '👟 Sneakers', '📷 Cameras', '🕯️ Candles', '📚 Books', '🧴 Skincare', '🎒 Bags', '🪑 Furniture', '🎨 Art'];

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