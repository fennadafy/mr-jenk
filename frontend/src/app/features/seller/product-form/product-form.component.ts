import { Component, EventEmitter, inject, Output, signal } from '@angular/core';
import { ProductService } from '../../../core/product/product.service';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MediaResponse, NewProduct, Product, UpdatePrDTO } from '../../../core/product/product.model';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ActivatedRoute, Router } from '@angular/router';
import { environment } from '../../../../environment/environment';
import { UserService } from '../../../core/user/user.service';

@Component({
    standalone: true,
    selector: 'app-new-product',
    imports: [ReactiveFormsModule, MatFormFieldModule],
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

    private readonly MAX_FILE_SIZE = 2 * 1024 * 1024;

    private readonly ALLOWED_FILE_TYPES = new Set([
        'image/jpeg',
        'image/png',
        'image/gif',
        'image/webp'
    ]);

    fileErr = signal<string | null>(null);

    constructor(private fb: FormBuilder) {
        this.newPrForm = this.fb.group({
            name: ['', [Validators.required, Validators.minLength(5), Validators.maxLength(20), Validators.pattern(/^(?=(?:.*\S){5})[\s\S]*$/),]],
            description: ['', [Validators.required]],
            price: [0, [Validators.required, Validators.min(0.01)]],
            quantity: [1, [Validators.required, Validators.min(1)]]
        });
    }

    private validateFile(file: File): string | null {
        if (file.size === 0) {
            return `${file.name}: Empty files are not allowed.`;
        }

        if (!this.ALLOWED_FILE_TYPES.has(file.type)) {
            return `${file.name}: Unsupported image format.`;
        }

        if (file.size > this.MAX_FILE_SIZE) {
            return `${file.name}: File size must not exceed 2 MB.`;
        }

        return null;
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
        this.fileErr.set(null);

        if (!files.length) return;

        const validFiles: File[] = [];
        const errs: string[] = [];

        // generate preview urls for the new files only
        for (const file of files) {
            const err = this.validateFile(file);
            if (err) {
                errs.push(err);
                continue;
            }
            validFiles.push(file);
        }

        this.selectedFiles = [...this.selectedFiles, ...validFiles];

        for (const file of validFiles) {
            this.images.push(URL.createObjectURL(file));
        }

        if (errs.length > 0) {
            this.fileErr.set(errs.join('\n'));
        }

        if (validFiles.length > 0) {
            this.activeIndex = this.images.length - files.length;
        }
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

        this.productService.update(this.productId, updatedPr, this.selectedFiles, this.filesIds).subscribe({
            next: (resp) => {
                this.snack.open('PRODUCT UPDATED SUCCESSFULLY', 'Close', { duration: 5000 });

                this.router.navigate(['/product', this.productId]);
            },

            error: (err) => {
                console.error('UPDATE ERROR => ', err);
                let errorResponse = err.error;
                if (typeof errorResponse?.errMessage === 'string') {
                    try {
                        errorResponse = JSON.parse(errorResponse.errMessage);
                    } catch {
                        console.log("ERROR IN PARDING RESP ERR:", errorResponse?.errMessage);
                    }
                }

                const fields = errorResponse?.fields;

                if (fields && Object.keys(fields).length > 0) {
                    this.errMessage = Object.values(fields).join('\n');
                } else {
                    this.errMessage = errorResponse?.errMessage
                        ?? errorResponse?.message ?? 'Unable to update product';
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
                    let errorResponse = err.error;
                    if (typeof errorResponse?.errMessage === 'string') {
                        try {
                            errorResponse = JSON.parse(errorResponse.errMessage);
                        } catch {
                            console.log("ERROR IN PARDING RESP ERR:", errorResponse?.errMessage);
                        }
                    }

                    const fields = errorResponse?.fields;

                    if (fields && Object.keys(fields).length > 0) {
                        this.errMessage = Object.values(fields).join('\n');
                    } else {
                        this.errMessage = errorResponse?.errMessage
                            ?? errorResponse?.message ?? 'An unexpected error';
                    }
                    this.snack.open(this.errMessage, 'Close', { duration: 10000 });

                }
            }
        )
    }
}