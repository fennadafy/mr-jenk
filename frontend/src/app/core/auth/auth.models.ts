export type Role = 'CLIENT' | 'SELLER' | 'ADMIN';
export interface LoginRequest { email: string; password: string; }
export interface RegisterRequest { name: string; email: string; password: string; role: 'CLIENT' | 'SELLER'; }
export interface LoginResponse { token: string; tokenType: string; expiresIn: number; }