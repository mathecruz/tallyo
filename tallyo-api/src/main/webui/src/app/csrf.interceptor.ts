import { HttpInterceptorFn } from '@angular/common/http';

/**
 * The session travels in an HttpOnly cookie. The API only accepts changes made
 * with it when this header is present, since other sites cannot send it.
 */
export const csrfInterceptor: HttpInterceptorFn = (req, next) =>
  next(req.clone({ setHeaders: { 'X-Requested-With': 'tallyo' } }));
