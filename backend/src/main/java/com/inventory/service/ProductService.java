package com.inventory.service;
import com.inventory.dto.request.ProductRequest;
import com.inventory.dto.response.*;
import org.springframework.data.domain.Pageable;
public interface ProductService {
    ProductResponse create(ProductRequest r);
    ProductResponse update(Long id, ProductRequest r);
    void delete(Long id);
    ProductResponse findById(Long id);
    PageResponse<ProductResponse> findAll(String search, Pageable p);
    PageResponse<ProductResponse> findByCompany(String nit, Pageable p);
}
