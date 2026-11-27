import { Routes } from '@angular/router';
import { roleGuard } from './core/auth/role.guard';
import { authGuard } from './core/auth/auth.guard';

// Defines which URLs exist in your Angular application
export const routes: Routes = [
    {
        path: '', pathMatch: 'full',
        loadChildren: () => import('./features/home/home.routes').then(m => m.HOME_ROUTES)
    },
    { path: 'login', loadComponent: () => import('./features/auth/login/login').then(m => m.Login) },
    { path: 'register', loadComponent: () => import('./features/auth/register/register').then(m => m.Register) },
    {
        path: 'profile', canActivate: [authGuard],
        loadComponent: () => import('./features/profile/profile').then(m => m.Profile)
    },
    // {
    //     path: 'seller', canActivate: [roleGuard], data: { role: 'SELLER' },
    //     // loadChildren: () => import('./features/seller/seller.routes').then(m => m.SELLER_ROUTES)
    // },
    { path: '**', redirectTo: '' },
];