// core/user/user.model.ts
import { Role } from '../auth/auth.models';
export interface User { id: string; name: string; email: string; role: Role; avatar: string | null; }