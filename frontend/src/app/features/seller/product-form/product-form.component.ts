import { Component, EventEmitter, inject, Output, signal } from '@angular/core';
import { ProductService } from '../../../core/product/product.service';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MediaResponse, NewProduct, Product, UpdatePrDTO } from '../../../core/product/product.model';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ActivatedRoute, Router } from '@angular/router';
import { environment } from '../../../../environment/environment';
import { UserService } from '../../../core/user/user.service';

@Component({
    standalone: true,
    selector: 'app-new-product',
    imports: [ReactiveFormsModule],
    templateUrl: 'product-form.component.html',
    styleUrl: './product-form.component.scss'
})

export class ProducrFormComponent {
    private productService = inject(ProductService);
    private userService = inject(UserService);

    newPrForm: FormGroup;
    selectedFiles: File[] = [];
    public snack = inject(MatSnackBar);
    router = inject(Router);

    errMessage: string = "";
    // successMessage: String = "";
    @Output() productCreated = new EventEmitter<Product>();
    isSubmitting = false;

    images: string[] = [];
    activeIndex = 0;

    //EDIT PR
    private route = inject(ActivatedRoute);
    editMode = signal(false);
    productId: string | null = null;
    filesIds: string[] = [];
    existingImages: MediaResponse[] = [];

    constructor(private fb: FormBuilder) {
        this.newPrForm = this.fb.group({
            name: ['', [Validators.required, Validators.minLength(5), Validators.maxLength(20), Validators.pattern(/^(?=(?:.*\S){5})[\s\S]*$/),]],
            description: ['', [Validators.required]],
            price: [0, [Validators.required, Validators.min(0.01)]],
            quantity: [1, [Validators.required, Validators.min(1)]]
        });
    }

    currency(): string {
        return `${this.userService.currency().sym}  `;
    }


    ngOnInit(): void {
        this.route.paramMap.subscribe(params => {
            const id = params.get('id');

            if (id) {
                this.editMode.set(true);
                this.productId = id;
                this.loadProduct(id);
            } else {
                this.editMode.set(false);
                this.productId = null;
            }

        });
    }

    imageUrl(path: string | null | undefined): string {
        if (!path) return '';
        return `${environment.mediaUrl}/${path.replace(/^\/+/, '')}`;
    }

    loadProduct(id: string): void {
        this.isSubmitting = true;
        this.productService.getById(id).subscribe({

            next: (prData) => {
                const product = prData;
                this.newPrForm.patchValue({
                    name: product.name,
                    description: product.description,
                    price: product.price,
                    quantity: product.quantity
                });

                this.existingImages = product.media ?? [];
                this.filesIds = [];
                this.images = this.existingImages.map(
                    image => this.imageUrl(image.imagePath)
                );

                this.activeIndex = 0;
                this.isSubmitting = false;
            },

            error: (err) => {
                console.error(err);
                this.isSubmitting = false;
            }

        });
    }

    onFIleSelected(event: Event): void {
        const input = event.target as HTMLInputElement;
        const files = Array.from(input.files ?? []);
        if (!files.length) return;

        this.selectedFiles = [...this.selectedFiles, ...files];

        // generate preview urls for the new files only
        for (const file of files) {
            this.images.push(URL.createObjectURL(file));
        }
        this.activeIndex = this.images.length - files.length;
        input.value = '';
    }

    removeImage(index: number): void {
        const removedImage = this.images[index];
        if (index < this.existingImages.length) {
            const removedExisting = this.existingImages[index];
            this.filesIds.push(removedExisting.id);
            this.existingImages.splice(index, 1);
        } else {
            const newFileIndex = index - this.existingImages.length;
            URL.revokeObjectURL(removedImage);
            this.selectedFiles.splice(newFileIndex, 1);
        }

        this.images.splice(index, 1);
        if (this.activeIndex >= this.images.length) {
            this.activeIndex = Math.max(0, this.images.length - 1);
        }
    }

    resetForm(): void {
        if (!this.editMode()) {
            this.newPrForm.reset({ name: '', description: '', price: null, quantity: 1 });
            this.images.forEach(url => {
                if (url.startsWith('blob:')) {
                    URL.revokeObjectURL(url);
                }
            });
            this.images = [];
            this.existingImages = [];
            this.selectedFiles = [];
            this.filesIds = [];
            this.activeIndex = 0;
            this.errMessage = '';
        }
    }

    onCreate(): void {
        if (this.newPrForm.invalid) {
            this.newPrForm.markAllAsTouched();
            this.snack.open(JSON.stringify('INVALID FORM', null, 2), 'Close', { duration: 10000 });
            return;
        }
        if (this.editMode()) {
            this.updatePr();
            return;
        }
        this.createPr();
    }

    updatePr(): void {
        if (!this.productId) return;
        const updatedPr: UpdatePrDTO = this.newPrForm.getRawValue();
        console.log('-------------New files:', this.selectedFiles);
        console.log('-------------Images to delete:', this.filesIds);

        this.productService.update(this.productId, updatedPr, this.selectedFiles, this.filesIds).subscribe({
            next: (resp) => {
                console.log('PRODUCT UPDATED => ', resp);
                this.snack.open('PRODUCT UPDATED SUCCESSFULLY', 'Close', { duration: 5000 });

                this.router.navigate(['/product', this.productId]);
            },

            error: (err) => {
                console.error('UPDATE ERROR => ', err);
                let errorResponse = err.error;
                if (typeof errorResponse?.errMessage === 'string') {
                    try {
                        errorResponse = JSON.parse(errorResponse.errMessage);
                        console.log("000001", errorResponse.errMessage);
                    } catch {
                        console.log("-----------------------------------------------ERROR");
                    }
                }

                const fields = errorResponse?.fields;

                if (fields && Object.keys(fields).length > 0) {
                    this.errMessage = Object.values(fields).join('\n');
                    console.log("000002", this.errMessage);
                } else {
                    this.errMessage = errorResponse?.errMessage
                        ?? errorResponse?.message ?? 'Unable to update product';
                    console.log("000003", this.errMessage);
                }
                this.snack.open(this.errMessage, 'Close', { duration: 10000 });

            }
        });
    }

    createPr() {
        const newPr: NewProduct = this.newPrForm.getRawValue();
        this.productService.create(newPr, this.selectedFiles).subscribe(
            {
                next: (product) => {
                    console.log("PRODUCT CREATED => ", product);
                    this.productCreated.emit(product);
                    this.newPrForm.reset({
                        name: '', description: "", price: 0, quantity: 0
                    });
                    this.selectedFiles = [];
                    this.snack.open(JSON.stringify("CREATED SUCCESSFILLY", null, 2), 'Close', { duration: 10000 });
                    // this.productService.openPrForm.set(false);
                    this.router.navigate(['/home']);
                },

                error: (err) => {
                    console.log("--------ERROR => ", err);
                    if (err.error?.fields) {
                        this.errMessage = Object.values(err.error.fields).join(', ').toString();
                        this.snack.open(JSON.stringify(this.errMessage, null, 2), 'Close', { duration: 10000 });
                        console.log("ERROR FIELD => ", this.errMessage);
                    } else {
                        this.errMessage = err.error?.errMessage ?? err.error?.message ?? 'an unexpected error';
                        this.snack.open(JSON.stringify(this.errMessage, null, 2), 'Close', { duration: 10000 });
                    }
                }
            }
        )
    }
}