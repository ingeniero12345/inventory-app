export interface LoginRequest { email: string; password: string }
export interface AuthResponse { token: string; tokenType: string; email: string; name: string; role: 'ADMIN' | 'EXTERNAL' }

export interface Company { nit: string; name: string; address?: string; phone?: string; createdAt?: string; updatedAt?: string }
export interface CompanyRequest { nit: string; name: string; address?: string; phone?: string }

export interface Category { id: number; name: string; description?: string }

export interface Product {
  id: number; code: string; name: string; characteristics?: string;
  priceCop: number; priceUsd?: number; priceEur?: number; priceGbp?: number;
  companyNit: string; companyName?: string; categories?: Category[]; active: boolean; createdAt?: string
}
export interface ProductRequest {
  code: string; name: string; characteristics?: string;
  priceCop: number; priceUsd?: number; priceEur?: number; priceGbp?: number;
  companyNit: string; categoryIds?: number[]
}

export interface InventoryItem {
  id: number; productId: number; productCode: string; productName: string;
  productPriceCop: number; productPriceUsd?: number;
  companyNit: string; companyName: string;
  quantity: number; minStock: number; lowStock: boolean; updatedAt?: string
}
export interface InventoryRequest { productId: number; companyNit: string; quantity: number; minStock?: number }

export interface ApiResponse<T> { success: boolean; message: string; data: T; timestamp: string }
export interface PageResponse<T> { content: T[]; page: number; size: number; totalElements: number; totalPages: number; last: boolean }
export interface EmailRequest { to: string; subject: string; body?: string; companyNit: string }
