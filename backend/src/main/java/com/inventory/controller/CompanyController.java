package com.inventory.controller;

import com.inventory.dto.request.CompanyRequest;
import com.inventory.dto.response.*;
import com.inventory.service.CompanyService;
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
@RequestMapping("/api/companies")
@RequiredArgsConstructor
@Tag(name = "Companies")
@SecurityRequirement(name = "bearerAuth")
public class CompanyController {

    private final CompanyService service;

    @GetMapping
    @Operation(summary = "List companies (all authenticated users)")
    public ResponseEntity<ApiResponse<PageResponse<CompanyResponse>>> findAll(
        @RequestParam(required=false) String search,
        @RequestParam(defaultValue="0") int page,
        @RequestParam(defaultValue="10") int size) {
        Pageable p = PageRequest.of(page, size, Sort.by("name"));
        return ResponseEntity.ok(ApiResponse.success(service.findAll(search, p)));
    }

    @GetMapping("/{nit}")
    @Operation(summary = "Get company by NIT")
    public ResponseEntity<ApiResponse<CompanyResponse>> findById(@PathVariable String nit) {
        return ResponseEntity.ok(ApiResponse.success(service.findById(nit)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create company [ADMIN]")
    public ResponseEntity<ApiResponse<CompanyResponse>> create(@Valid @RequestBody CompanyRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(service.create(req), "Company created"));
    }

    @PutMapping("/{nit}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update company [ADMIN]")
    public ResponseEntity<ApiResponse<CompanyResponse>> update(
        @PathVariable String nit, @Valid @RequestBody CompanyRequest req) {
        return ResponseEntity.ok(ApiResponse.success(service.update(nit, req), "Company updated"));
    }

    @DeleteMapping("/{nit}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete company [ADMIN]")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String nit) {
        service.delete(nit);
        return ResponseEntity.ok(ApiResponse.success(null, "Company deleted"));
    }
}
