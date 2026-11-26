import { Component, inject, signal, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';
import { UserService } from '../../core/user/user.service';

import { ProductService } from '../../core/product/product.service';
import { FeedResponse, Product } from '../../core/product/product.model';
import { environment } from '../../../environment/environment';
// import { ProducrFormComponent } from '../seller/product-form/product-form.component';
// import { NavbarComponent } from '../../shared/components/navbar/navbar.component';
// import { FooterComponent } from '../../shared/components/footer/footer.component';
import { Router } from '@angular/router';
import { AsyncPipe } from '@angular/common';

@Component({
  standalone: true,
  selector: 'app-home',
  imports: [],
  templateUrl: 'home.component.html',
  styleUrl: './home.component.scss'
})

export class HomeComponent implements OnInit {
  auth = inject(AuthService);
  private userService = inject(UserService);
  private productService = inject(ProductService);
  private router = inject(Router);
  feed = signal<FeedResponse<Product> | null>(null);
  productsError = signal<string | null>(null);
  productsLoading = signal(false);
  maxIMages = 4;


  private page = 0;
  private readonly size = 100;
  // openPrForm = signal(false);
  // openPrForm = this.productService.openPrForm;

  // selectedCountry = 'MA';

  // onCountryChange(event: Event): void {
  //   const select = event.target as HTMLSelectElement;
  //   this.selectedCountry = select.value;
  // }

  newProduct() {
    // this.productService.openPrForm.set(true);
    this.router.navigate(['/new-product']);
  }

  formatPrice(price: number | null): string {
    if (price === null) return '—';

    const currencies: Record<string, string> = {
      MA: 'MAD',
      FR: 'EUR',
      GB: 'GBP',
      US: 'USD',
      AE: 'AED',
      CA: 'CAD'
    };

    const currency = currencies[this.userService.selectedCountry] || 'MAD';

    return new Intl.NumberFormat('en', {
      style: 'currency',
      currency
    }).format(price);
  }


  // Store the selected image index for each product
  selectedImages = signal<Record<string, number>>({});

  getSelectedImageIndex(productId: string): number {
    return this.selectedImages()[productId] ?? 0;
  }

  selectProductImage(productId: string, index: number): void {
    this.selectedImages.update(current => ({
      ...current,
      [productId]: index
    }));
  }

  // NewPRFOrm() {
  //   this.productService.openPrForm.set(true);
  // }

  ngOnInit(): void {
    // this.loadProfile();
    this.loadPRoducts();
  }

  onPrCreated(product: Product): void {
    const current = this.feed();
    if (!current) {
      return;
    }
    const updatedFEed = { ...current, products: [product, ...current.products] };
    this.feed.set(updatedFEed);
  }

  private loadPr(id: string) {
    this.productService.getById(id).subscribe({
      next: product => {
        console.log('------->Product details:', product);
      },
      error: err => {
        console.error('Failed to load product details:', err);
      }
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

  isAvailable(p: any): boolean {
    return (p.quantity ?? 0) > 0;
  }

  isLowStock(p: any): boolean {
    return (p.quantity ?? 0) > 0 && p.quantity <= 3;
  }

  viewPrDetails(productId: string): void {
    console.log("START FETCHING PRODUCT DATA", productId);
    this.router.navigate(['/product', productId]);
    this.loadPr(productId);
  }
}