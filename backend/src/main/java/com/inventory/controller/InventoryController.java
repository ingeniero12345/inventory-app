package com.inventory.controller;

import com.inventory.dto.request.*;
import com.inventory.dto.response.*;
import com.inventory.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Inventory")
@SecurityRequirement(name = "bearerAuth")
public class InventoryController {

    private final InventoryService inventoryService;
    private final EmailService emailService;

    @GetMapping("/company/{nit}")
    public ResponseEntity<ApiResponse<PageResponse<InventoryResponse>>> byCompany(
        @PathVariable String nit,
        @RequestParam(defaultValue="0") int page,
        @RequestParam(defaultValue="20") int size) {
        Pageable p = PageRequest.of(page, size, Sort.by("updatedAt").descending());
        return ResponseEntity.ok(ApiResponse.success(inventoryService.findByCompany(nit, p)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<InventoryResponse>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(inventoryService.findById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<InventoryResponse>> save(@Valid @RequestBody InventoryRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(inventoryService.save(req), "Inventory entry created"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<InventoryResponse>> update(
        @PathVariable Long id, @Valid @RequestBody InventoryRequest req) {
        return ResponseEntity.ok(ApiResponse.success(inventoryService.update(id, req), "Inventory updated"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        inventoryService.delete(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Inventory entry removed"));
    }

    @GetMapping("/company/{nit}/pdf")
    @Operation(summary = "Download inventory PDF")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable String nit) {
        byte[] pdf = inventoryService.generatePdf(nit);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "inventory_" + nit + ".pdf");
        return ResponseEntity.ok().headers(headers).body(pdf);
    }

    @PostMapping("/company/{nit}/send-email")
    @Operation(summary = "Send inventory PDF by email")
    public ResponseEntity<ApiResponse<Void>> sendEmail(
        @PathVariable String nit, @Valid @RequestBody EmailRequest req) {
        req.setCompanyNit(nit);
        emailService.sendInventoryPdf(req);
        return ResponseEntity.ok(ApiResponse.success(null, "PDF sent to " + req.getTo()));
    }
}
