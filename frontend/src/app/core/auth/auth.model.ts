// export interface LoginRequest {
//     email: string;
//     password: string;
// }

// export interface AuthResponse {
//     token: string;
// }

export interface DecodedUser {
    sub?: string;
    userID?: string;
    email?: string;
    role?: string;
    exp?: number;
}
// export interface DecodedUser {
//     // userID?: string;
//     // exp?: number;
//     sub?: string;
//     userID?: string;
//     email?: string;
//     role?: string;
//     exp?: number;
// }
