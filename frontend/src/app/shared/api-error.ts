import { HttpErrorResponse } from '@angular/common/http';
import { ApiError } from '../core/model';

/** Message lisible à partir d'une erreur HTTP de l'API (format ApiError). */
export function apiErrorMessage(error: unknown, fallback = 'Une erreur est survenue. Réessayez.'): string {
  if (error instanceof HttpErrorResponse) {
    if (error.status === 0) return 'Serveur injoignable. Vérifiez que le backend est démarré.';
    const body = error.error as Partial<ApiError> | null;
    if (body?.fieldErrors && Object.keys(body.fieldErrors).length) {
      return Object.values(body.fieldErrors).join(' · ');
    }
    if (body?.message) return body.message;
  }
  return fallback;
}
