import { api } from 'src/boot/axios'
import type { ApiResponse, PageResponse, Company, CompanyRequest, Product, ProductRequest, InventoryItem, InventoryRequest, Category, EmailRequest } from 'src/types'

export const companyService = {
  getAll: (params?: object) => api.get<ApiResponse<PageResponse<Company>>>('/api/companies', { params }),
  getById: (nit: string) => api.get<ApiResponse<Company>>(`/api/companies/${nit}`),
  create: (data: CompanyRequest) => api.post<ApiResponse<Company>>('/api/companies', data),
  update: (nit: string, data: CompanyRequest) => api.put<ApiResponse<Company>>(`/api/companies/${nit}`, data),
  delete: (nit: string) => api.delete<ApiResponse<void>>(`/api/companies/${nit}`),
}

export const productService = {
  getAll: (params?: object) => api.get<ApiResponse<PageResponse<Product>>>('/api/products', { params }),
  getByCompany: (nit: string, params?: object) => api.get<ApiResponse<PageResponse<Product>>>(`/api/products/company/${nit}`, { params }),
  getById: (id: number) => api.get<ApiResponse<Product>>(`/api/products/${id}`),
  create: (data: ProductRequest) => api.post<ApiResponse<Product>>('/api/products', data),
  update: (id: number, data: ProductRequest) => api.put<ApiResponse<Product>>(`/api/products/${id}`, data),
  delete: (id: number) => api.delete<ApiResponse<void>>(`/api/products/${id}`),
}

export const inventoryService = {
  getByCompany: (nit: string, params?: object) => api.get<ApiResponse<PageResponse<InventoryItem>>>(`/api/inventory/company/${nit}`, { params }),
  save: (data: InventoryRequest) => api.post<ApiResponse<InventoryItem>>('/api/inventory', data),
  update: (id: number, data: InventoryRequest) => api.put<ApiResponse<InventoryItem>>(`/api/inventory/${id}`, data),
  delete: (id: number) => api.delete<ApiResponse<void>>(`/api/inventory/${id}`),
  downloadPdf: (nit: string) => api.get(`/api/inventory/company/${nit}/pdf`, { responseType: 'blob' }),
  sendEmail: (nit: string, data: EmailRequest) => api.post<ApiResponse<void>>(`/api/inventory/company/${nit}/send-email`, data),
}

export const categoryService = {
  getAll: () => api.get<ApiResponse<Category[]>>('/api/categories'),
}
