package com.inventory.service;
import com.inventory.dto.request.CompanyRequest;
import com.inventory.dto.response.*;
import org.springframework.data.domain.Pageable;
public interface CompanyService {
    CompanyResponse create(CompanyRequest r);
    CompanyResponse update(String nit, CompanyRequest r);
    void delete(String nit);
    CompanyResponse findById(String nit);
    PageResponse<CompanyResponse> findAll(String search, Pageable p);
}
