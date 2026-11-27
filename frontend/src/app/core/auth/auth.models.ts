// core/auth/auth.models.ts
export type Role = 'CLIENT' | 'SELLER' | 'ADMIN';
// Angular application needs to know the structure of the data it sends to and receives from the backend
export interface LoginRequest { email: string; password: string; }
export interface RegisterRequest { name: string; email: string; password: string; role: 'CLIENT' | 'SELLER'; }
export interface LoginResponse { token: string; tokenType: string; expiresIn: number; }