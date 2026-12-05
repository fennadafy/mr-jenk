import { Component, OnInit, inject, ChangeDetectorRef, signal, DestroyRef } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ProductService } from '../../core/product/product.service';
import { Product } from '../../core/product/product.model';
import { AuthService } from '../../core/auth/auth.service';
import { environment } from '../../../environment/environment';
import { timer } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ConfirmActs } from '../../shared/components/confirmDialog/confirmD.component';
import { UserService } from '../../core/user/user.service';

@Component({
    selector: 'app-product-detail',
    standalone: true,
    imports: [RouterLink, MatIconModule, MatButtonModule],
    templateUrl: './product-details.component.html',
    styleUrl: './product-details.component.scss'
})
export class PrDetailComponent implements OnInit {
    private userService = inject(UserService);
    private route = inject(ActivatedRoute);
    private router = inject(Router);
    private productService = inject(ProductService);
    private authService = inject(AuthService);
    private cdr = inject(ChangeDetectorRef);
    private destroyRef = inject(DestroyRef);
    currency = 'USD';
    private snack = inject(MatSnackBar);

    product = signal<Product | null>(null);
    loading = signal(true);
    error = signal<string | null>(null);
    selectedImage = 0;

    isPrOwner(): boolean {
        const currentUserId = this.authService.user()?.sub ?? null;
        return !!this.product() && currentUserId === this.product()?.ownerId;
    }

    formatPrice(price: number | null | undefined): string {
        return `${this.userService.currency().code} ${price}`;
    }

    get currentUserId(): string | null {
        return this.authService.user()?.sub ?? null;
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


    updateProduct(): void {
        const id = this.product()?.id;
        if (!id) return;
        this.router.navigate(['/home/edit-product', id]);
    }


    deleteProduct(): void {
        const pr = this.product();
        if (!pr) return;

        const snackRef = this.snack.openFromComponent(
            ConfirmActs,
            {
                data: { productName: pr.name },
                duration: 10000,
                horizontalPosition: 'center',
                verticalPosition: 'top',
                panelClass: ['delete-confirm-panel']
            }
        );

        snackRef.onAction().subscribe(() => {
            this.productService.delete(pr.id).subscribe({
                next: () => {
                    this.router.navigate(['/home']);
                    this.snack.open('Product deleted successfully', 'Close', {
                        duration: 4000,
                        horizontalPosition: 'end',
                        verticalPosition: 'top'
                    });
                },

                error: (err) => {
                    console.error('DELETE ERROR => ', err);
                    this.snack.open(
                        err.error?.errMessage ?? 'Unable to delete product',
                        'Close',
                        { duration: 5000 }
                    );
                }
            });
        });
    }
}