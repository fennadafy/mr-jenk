import { Injectable, inject, signal } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { environment } from '../../../environment/environment';
import { ApiResponse, FeedResponse, Product, NewProduct, UpdatePrDTO } from './product.model';

@Injectable({ providedIn: 'root' })
export class ProductService {
    private http = inject(HttpClient);
    private readonly base = `${environment.apiUrl}/api/miapp/products`;
    // openPrForm = signal(false);

    list(page = 0, size = 10): Observable<FeedResponse<Product>> {
        const params = new HttpParams().set('page', page).set('size', size);
        return this.http
            .get<ApiResponse<FeedResponse<Product>>>(this.base, { params })
            .pipe(map(res => res.data));
    }

    getImageUrl(id: string): string {
        return `${environment.apiUrl}/api/media/images/${id}/content`;
    }

    getById(id: string): Observable<Product> {
        return this.http
            .get<ApiResponse<Product>>(`${this.base}/${id}`)
            .pipe(map(res => res.data));
    }

    delete(id: string): Observable<ApiResponse<null>> {
        return this.http.delete<ApiResponse<null>>(`${this.base}/${id}`);
    }

    create(newProduct: NewProduct, files: File[] = []): Observable<Product> {
        const formDAta = new FormData();
        formDAta.append('product', new Blob([JSON.stringify(newProduct)], {
            type: 'application/json'
        }));

        files.forEach(f => {
            formDAta.append('files', f);
        });
        return this.http.post<ApiResponse<Product>>(`${this.base}/create`, formDAta)
            .pipe(map(res => res.data));
    }

    update(id: string, product: UpdatePrDTO, files: File[], filesIds: string[]) {
        const formData = new FormData();
        formData.append('product', new Blob([JSON.stringify(product)], { type: 'application/json' }));

        files.forEach(file => {
            formData.append('files', file);
        });

        filesIds.forEach(id => {
            formData.append('filesIds', id);
        });

        return this.http.patch<ApiResponse<Product>>(
            `${this.base}/${id}`,
            formData
        );
    }
}
