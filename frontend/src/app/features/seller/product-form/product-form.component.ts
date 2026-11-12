import { Component, EventEmitter, inject, Output } from '@angular/core';
import { ProductService } from '../../../core/product/product.service';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { NewProduct, Product } from '../../../core/product/product.model';
import { MatSnackBar } from '@angular/material/snack-bar';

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

    errMessage: String = "";
    // successMessage: String = "";
    @Output() productCreated = new EventEmitter<Product>();
    isSubmitting = false;

    images: string[] = [];
    activeIndex = 0;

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