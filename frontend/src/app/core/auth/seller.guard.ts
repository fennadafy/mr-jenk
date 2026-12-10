import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

export const sellerGuard: CanActivateFn = () => {
    const auth = inject(AuthService);
    const router = inject(Router);

    if (!auth.isLoggedIn()) {
        return router.createUrlTree(['/login']);
    }

    const user = auth.user();
    // console.log('IN SELLER GUARD => ', user);
    // if (!user || user.role !== 'SELLER') {
    //     return router.createUrlTree(['/login']);
    // }

    return true;
};