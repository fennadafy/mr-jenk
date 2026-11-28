// core/media/media-url.ts
import { environment } from '../../../environment/environment';

export function mediaSrc(stored: string | null | undefined): string | null {
  if (!stored) return null;
  if (/^https?:\/\//i.test(stored)) return stored;
  if (stored.startsWith('/api/')) return `${environment.apiUrl}${stored}`;
  return `${environment.mediaUrl}/${stored.replace(/^\/+/, '')}`;
}