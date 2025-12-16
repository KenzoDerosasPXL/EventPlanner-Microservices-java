import { inject } from '@angular/core';
import { CanActivateFn, Router, ActivatedRouteSnapshot } from '@angular/router';
import { AuthService } from "../../core/auth/auth.service";
import { UserRole } from '../../shared/models/auth.model';

export const roleGuard: CanActivateFn = (route: ActivatedRouteSnapshot) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  const allowed: UserRole[] = route.data['roles'] ?? [];
  const current = auth.role();

  if (!current || !allowed.includes(current)) {
    router.navigate(['/']);
    return false;
  }
  return true;
};
