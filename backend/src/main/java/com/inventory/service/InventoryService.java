package com.inventory.service;
import com.inventory.dto.request.InventoryRequest;
import com.inventory.dto.response.*;
import org.springframework.data.domain.Pageable;
public interface InventoryService {
    InventoryResponse save(InventoryRequest r);
    InventoryResponse update(Long id, InventoryRequest r);
    void delete(Long id);
    InventoryResponse findById(Long id);
    PageResponse<InventoryResponse> findByCompany(String nit, Pageable p);
    byte[] generatePdf(String nit);
}
