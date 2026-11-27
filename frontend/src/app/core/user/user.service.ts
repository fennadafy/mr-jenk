// core/user/user.service.ts
import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environment/environment';
import { User } from './user.model';

@Injectable({ providedIn: 'root' })
export class UserService {
  private http = inject(HttpClient);
  private base = `${environment.apiUrl}/api/users`;

  getMe(): Observable<User> {
    return this.http.get<User>(`${this.base}/me`);
  }

  updateMe(name: string): Observable<User> {
    return this.http.put<User>(`${this.base}/me`, { name });
  }

  uploadAvatar(file: File): Observable<User> {
    const form = new FormData();
    form.append('file', file);                      
    return this.http.post<User>(`${this.base}/me/avatar`, form); 
  }
}