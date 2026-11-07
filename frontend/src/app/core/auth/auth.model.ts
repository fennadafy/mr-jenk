export interface LoginRequest {
    email: string;
    password: string;
}

export interface AuthResponse {
    token: string;
}

export interface DecodedUser {
    userID?: string;
    exp?: number;
}