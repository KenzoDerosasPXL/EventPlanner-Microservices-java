import { inject } from '@angular/core';
import {
  HttpInterceptorFn,
  HttpRequest,
  HttpHandlerFn,
} from '@angular/common/http';
import { AuthService } from './auth.service';

export const authHeaderInterceptor: HttpInterceptorFn = (
  req: HttpRequest<unknown>,
  next: HttpHandlerFn
) => {
  const authService = inject(AuthService);
  const user = authService.user();

  if (!user) {
    return next(req);
  }

  const cloned = req.clone({
    setHeaders: {
      'X-User-Name': user.username,
      'X-User-Role': user.role,
    },
  });

  return next(cloned);
};
