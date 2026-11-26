// import { Component, OnInit, inject } from '@angular/core';
// import { ActivatedRoute } from '@angular/router';

// @Component({
//     selector: 'app-product-detail',
//     standalone: true,
//     templateUrl: './product-details.component.html',
//     // styleUrl: './product-detail.component.scss'
// })
// export class PrDetailComponent implements OnInit {

//     // private route = inject(ActivatedRoute);

//     ngOnInit(): void {
//         // const productId = this.route.snapshot.paramMap.get('id');
//         // console.log('Product ID:', productId);
//     }
// }
import { Component, OnInit, inject, ChangeDetectorRef, signal, DestroyRef } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ProductService } from '../../core/product/product.service';
import { Product } from '../../core/product/product.model';
import { AuthService } from '../../core/auth/auth.service';
// import { AuthService } from '../../services/auth.service';
// import { Product } from '../../models/product.model';
// import { environment } from '../../../environments/environment';
import { environment } from '../../../environment/environment';
import { timer } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
@Component({
    selector: 'app-product-detail',
    standalone: true,
    imports: [RouterLink, MatIconModule, MatButtonModule],
    templateUrl: './product-details.component.html',
    styleUrl: './product-details.component.scss'
})
export class PrDetailComponent implements OnInit {

    private route = inject(ActivatedRoute);
    private router = inject(Router);
    private productService = inject(ProductService);
    private authService = inject(AuthService);
    private cdr = inject(ChangeDetectorRef);
    private destroyRef = inject(DestroyRef);
    currency = 'USD';

    product = signal<Product | null>(null);

    loading = signal(true);
    error = signal<string | null>(null);

    selectedImage = 0;

    get currentUserId(): string | null {
        return this.authService.user()?.userID ?? null;
    }

    get isOwner(): boolean {
        return !!this.product() &&
            this.currentUserId === this.product()?.ownerId;
    }

    imageUrl(path: string | null | undefined): string {
        if (!path) return '';
        return `${environment.mediaUrl}/${path.replace(/^\/+/, '')}`;
    }

    ngOnInit(): void {
        const id = this.route.snapshot.paramMap.get('id');
        console.log("PR ID => ", id);

        if (!id) {
            this.error.set('Product not found.');
            this.loading.set(false);
            return;
        }

        this.productService.getById(id).subscribe({
            next: (product) => {
                this.product.set(product);
                this.selectedImage = 0;

                console.log('PRODUCT:', product);
                console.log('IS OWNER:', this.isOwner);
                timer(2000)
                    .pipe(takeUntilDestroyed(this.destroyRef))
                    .subscribe(() => {
                        this.loading.set(false);
                        this.cdr.detectChanges();
                    });
            },
            error: (err) => {
                console.error(err);
                this.error.set('Unable to load this product.');
                this.loading.set(false);
            }
        });
    }

    selectImage(index: number): void {
        this.selectedImage = index;
    }

    // updateProduct(): void {
    //     if (!this.product()) return;

    //     this.router.navigate(['/edit-product', this.product()?.id]);
    // }

    updateProduct(): void {
        const id = this.product()?.id;

        if (!id) return;

        this.router.navigate(['/edit-product', id]);
    }

    deleteProduct(): void {
        if (!this.product()) return;

        if (!confirm(`Delete "${this.product()?.name}"?`)) return;

        // Connect your deleteProduct API method here.
    }
}