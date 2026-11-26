import { Component, EventEmitter, inject, Output, signal } from '@angular/core';
import { ProductService } from '../../../core/product/product.service';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MediaResponse, NewProduct, Product, UpdatePrDTO } from '../../../core/product/product.model';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ActivatedRoute, Router } from '@angular/router';
import { environment } from '../../../../environment/environment';

@Component({
    standalone: true,
    selector: 'app-new-product',
    imports: [ReactiveFormsModule],
    templateUrl: 'product-form.component.html',
    styleUrl: './product-form.component.scss'
})

export class ProducrFormComponent {
    private productService = inject(ProductService);
    newPrForm: FormGroup;
    selectedFiles: File[] = [];
    public snack = inject(MatSnackBar);
    router = inject(Router);


    errMessage: String = "";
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

                // Existing image IDs
                this.filesIds = product.media?.map(
                    (image: MediaResponse) => image.id
                ) ?? [];

                // Existing image URLs
                this.images = product.media?.map(
                    (image: MediaResponse) => this.imageUrl(image.imagePath)
                ) ?? [];

                this.activeIndex = 0;

                this.isSubmitting = false;
            },

            error: (err) => {
                console.error(err);
                this.isSubmitting = false;
            }

        });
    }

    constructor(private fb: FormBuilder) {
        this.newPrForm = this.fb.group({
            name: ['', Validators.required],
            description: ['', Validators.required],
            price: [0, Validators.required],
            quantity: [1, Validators.required]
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
        URL.revokeObjectURL(this.images[index]);
        this.images.splice(index, 1);
        this.selectedFiles.splice(index, 1);
        if (this.activeIndex >= this.images.length) {
            this.activeIndex = Math.max(0, this.images.length - 1);
        }
    }

    resetForm(): void {
        this.newPrForm.reset({ name: '', description: '', price: null, quantity: 1 });
        this.images.forEach((url) => URL.revokeObjectURL(url));
        this.images = [];
        this.selectedFiles = [];
        this.activeIndex = 0;
        this.errMessage = '';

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

        this.productService.update(
            this.productId,
            updatedPr,
            this.selectedFiles,
            this.filesIds
        ).subscribe({

            next: (response) => {

                console.log('PRODUCT UPDATED => ', response);

                this.snack.open(
                    'PRODUCT UPDATED SUCCESSFULLY',
                    'Close',
                    { duration: 5000 }
                );

                this.router.navigate(['/product', this.productId]);
            },

            error: (err) => {

                console.error('UPDATE ERROR => ', err);

                this.errMessage = err.error?.errMessage
                    ?? err.error?.message
                    ?? 'Unable to update product';

                this.snack.open(
                    this.errMessage = err.error?.errMessage ?? err.error?.message ?? 'an unexpected error',
                    'Close',
                    { duration: 10000 }
                );
            }
        });
    }
    createPr() {
        const newPr: NewProduct = this.newPrForm.getRawValue();
        this.productService.create(newPr, this.selectedFiles)
            .subscribe(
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
                        this.router.navigate(['']);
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