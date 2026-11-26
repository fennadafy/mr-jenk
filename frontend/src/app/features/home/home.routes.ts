import { Routes } from '@angular/router';
import { HomeComponent } from './home.component';
import { ProducrFormComponent } from '../seller/product-form/product-form.component';

export const HOME_ROUTES: Routes = [
    { path: '', component: HomeComponent },
    { path: 'new-product', component: ProducrFormComponent },
    { path: 'edit-product/:id', component: ProducrFormComponent }
];                                                                                                        