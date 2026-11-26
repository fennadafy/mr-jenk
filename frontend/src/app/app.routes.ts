import { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth.guard';
import { MainComponent } from './main-component';
// export const routes: Routes = [
//     {
//         path: 'login',
//         loadChildren: () => import('./features/auth/auth.routes').then(m => m.AUTH_ROUTES)
//     },
//     {
//         path: 'home',
//         canActivate: [authGuard],
//         loadChildren: () => import('./features/home/home.routes').then(m => m.HOME_ROUTES)
//     },
//     {
//         path: 'new-product',
//         // canActivate: [authGuard],
//         loadChildren: () => import('./features/home/home.routes').then(m => m.HOME_ROUTES)
//     },
//     { path: '', redirectTo: 'home', pathMatch: 'full' },
//     // { path: '**', redirectTo: 'home' }
// ];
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
            {
                path: 'login',
                loadChildren: () =>
                    import('./features/auth/auth.routes')
                        .then(m => m.AUTH_ROUTES)
            },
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
    }
];