import { Component, inject, signal, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';
import { UserService, UserResponse } from '../../core/user/user.service';

import { ProductService } from '../../core/product/product.service';
import { FeedResponse, Product } from '../../core/product/product.model';
import { environment } from '../../../environment/environment';

@Component({
  standalone: true,
  selector: 'app-home',
  imports: [RouterLink],
  templateUrl: 'home.component.html'
})

export class HomeComponent implements OnInit {
  auth = inject(AuthService);
  private userService = inject(UserService);
  private productService = inject(ProductService);

  profile = signal<UserResponse | null>(null);
  profileError = signal<string | null>(null);

  feed = signal<FeedResponse<Product> | null>(null);
  productsError = signal<string | null>(null);
  productsLoading = signal(false);

  private page = 0;
  private readonly size = 100;

  ngOnInit(): void {
    this.loadProfile();
    this.loadPRoducts();
  }

  private loadProfile() {
    const userId = this.auth.user()?.userID;
    if (!userId) {
      this.profileError.set('No user id in token');
      return;
    }
    this.userService.getById(userId).subscribe({
      next: user => this.profile.set(user),
      error: err => this.profileError.set(
        err.status === 404 ? 'User not found'
          : err.status === 401 ? 'Session expired — please log in again'
            : 'Failed to load profile'
      )
    });
  }

  private loadPRoducts() {
    this.productsLoading.set(true);
    this.productsError.set(null);

    this.productService.list(this.page, this.size).subscribe({
      next: feed => {
        this.feed.set(feed);
        this.productsLoading.set(false);
      },
      error: err => {
        this.productsLoading.set(false);
        this.productsError.set(
          err.status === 401 ? 'Session expired — please log in again'
            : 'Failed to load products'
        );
      }
    });
  }

  nextPage() {
    const f = this.feed();
    if (!f || !f.hasNext) {
      return;
    }
    this.page = f.page + 1;
    this.loadPRoducts();
  }

  prevPage() {
    if (this.page === 0) return;
    this.page--;
    this.loadPRoducts();
  }

  imageUrl(path: string | null | undefined): string {
    if (!path) return '';
    return `${environment.mediaUrl}/${path.replace(/^\/+/, '')}`;
  }

  isOwner(p: Product): boolean {
    return p.ownerId === this.auth.user()?.userID;
  }
}