export interface MediaResponse {
    id: string;
    imagePath: string;
    productId: string;
    sellerId: string;
}

export interface Product {
    id: string;
    name: string;
    description: string;
    price: number | null;
    quantity: number;
    ownerName: string;
    ownerEmail: string;
    ownerAvatar: string | null;
    ownerId: string;
    media: MediaResponse[];
}

export interface UpdatePrDTO {
    name: string;
    description: string;
    price: number;
    quantity: number;
}

export interface NewProduct {
    name: string;
    description: string;
    price: number;
    quantity: number;
}

export interface ApiResponse<T> {
    message: string;
    data: T;
}

export interface FeedResponse<T> {
    products: T[];
    page: number;
    size: number;
    hasNext: boolean;
}