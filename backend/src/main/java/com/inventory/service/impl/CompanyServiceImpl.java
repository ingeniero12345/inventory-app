package com.inventory.service.impl;

import com.inventory.dto.request.CompanyRequest;
import com.inventory.dto.response.*;
import com.inventory.entity.*;
import com.inventory.exception.*;
import com.inventory.repository.CompanyRepository;
import com.inventory.service.CompanyService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor @Transactional(readOnly = true)
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository repo;

    @Override @Transactional
    public CompanyResponse create(CompanyRequest r) {
        if (repo.existsByNit(r.getNit()))
            throw new BusinessException("Company with NIT " + r.getNit() + " already exists");
        Company c = Company.builder()
            .nit(r.getNit()).name(r.getName())
            .address(r.getAddress()).phone(r.getPhone())
            .createdBy(currentUser()).build();
        return toDto(repo.save(c));
    }

    @Override @Transactional
    public CompanyResponse update(String nit, CompanyRequest r) {
        Company c = get(nit);
        c.setName(r.getName()); c.setAddress(r.getAddress()); c.setPhone(r.getPhone());
        return toDto(repo.save(c));
    }

    @Override @Transactional
    public void delete(String nit) { repo.delete(get(nit)); }

    @Override
    public CompanyResponse findById(String nit) { return toDto(get(nit)); }

    @Override
    public PageResponse<CompanyResponse> findAll(String search, Pageable p) {
        Page<Company> page = (search != null && !search.isBlank())
            ? repo.search(search, p) : repo.findAll(p);
        return PageResponse.from(page.map(this::toDto));
    }

    private Company get(String nit) {
        return repo.findById(nit)
            .orElseThrow(() -> new ResourceNotFoundException("Company","nit",nit));
    }

    private CompanyResponse toDto(Company c) {
        return CompanyResponse.builder()
            .nit(c.getNit()).name(c.getName())
            .address(c.getAddress()).phone(c.getPhone())
            .createdAt(c.getCreatedAt()).updatedAt(c.getUpdatedAt()).build();
    }

    private User currentUser() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof User u) return u;
        return null;
    }
}
