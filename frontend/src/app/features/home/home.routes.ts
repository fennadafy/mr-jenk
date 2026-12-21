import { Routes } from '@angular/router';
import { HomeComponent } from './home.component';
import { ProducrFormComponent } from '../seller/product-form/product-form.component';
import { sellerGuard } from '../../core/guards/seller.guard';
import { authGuard } from '../../core/guards/auth.guard';

export const HOME_ROUTES: Routes = [
    { path: '', component: HomeComponent },
    { path: 'new-product', component: ProducrFormComponent, canActivate: [sellerGuard, authGuard] },
    { path: 'edit-product/:id', component: ProducrFormComponent, canActivate: [sellerGuard, authGuard] }
];                                                                                                        