import { Routes } from '@angular/router';
import { roleGuard } from './core/auth/role.guard';
import { authGuard } from './core/auth/auth.guard';
import { MainComponent } from './main-component';

// Defines which URLs exist in your Angular application
export const routes: Routes = [
    {
        path: '',
        component: MainComponent,
        children: [
            {
                // path: 'home',
                path: '',
                canActivate: [authGuard],
                loadChildren: () =>
                    import('./features/home/home.routes')
                        .then(m => m.HOME_ROUTES)
            },
            // {
            //     path: 'login',
            //     loadChildren: () =>
            //         import('./features/auth/auth.routes')
            //             .then(m => m.AUTH_ROUTES)
            // },
            {
                path: 'new-product',
                canActivate: [authGuard],
                loadChildren: () => import('./features/home/home.routes').then(m => m.HOME_ROUTES)
            },
            {
                path: 'product/:id',
                loadChildren: () => import('./features/seller/seller.routes').then(m => m.PR_ROUTES)
            }
        ]
    },
    //
    { path: 'login', loadComponent: () => import('./features/auth/login/login').then(m => m.Login) },
    { path: 'register', loadComponent: () => import('./features/auth/register/register').then(m => m.Register) },
    {
        path: 'profile', canActivate: [authGuard],
        loadComponent: () => import('./features/profile/profile').then(m => m.Profile)
    },
];