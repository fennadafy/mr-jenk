import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { MainComponent } from './main-component';
import { guestGuard } from './core/guards/guest.guard';

export const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    loadComponent: () => import('./features/landing/landing').then(m => m.Landing)
  },
  {
    path: '',
    component: MainComponent,
    children: [
      { path: 'home', loadChildren: () => import('./features/home/home.routes').then(m => m.HOME_ROUTES)},
      { path: 'product/:id', loadChildren: () => import('./features/seller/seller.routes').then(m => m.PR_ROUTES) },
    ]
  },

  {
    path: '',
    component: MainComponent,
    canActivate: [authGuard],
    children: [
      { path: 'profile', loadComponent: () => import('./features/profile/profile').then(m => m.Profile) },
    ]
  },

  {
    path: 'login', canActivate: [guestGuard],
    loadComponent: () => import('./features/auth/login/login').then(m => m.Login)
  },
  {
    path: 'register', canActivate: [guestGuard],
    loadComponent: () => import('./features/auth/register/register').then(m => m.Register)
  },
  { path: '**', redirectTo: '' },
];
