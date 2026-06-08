package com.inventory.service.impl;

import com.inventory.dto.request.ProductRequest;
import com.inventory.dto.response.*;
import com.inventory.entity.*;
import com.inventory.exception.*;
import com.inventory.repository.*;
import com.inventory.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;

@Service @RequiredArgsConstructor @Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepo;
    private final CompanyRepository companyRepo;
    private final CategoryRepository categoryRepo;

    @Override @Transactional
    public ProductResponse create(ProductRequest r) {
        if (productRepo.existsByCode(r.getCode()))
            throw new BusinessException("Product code already exists: " + r.getCode());
        Company company = companyRepo.findById(r.getCompanyNit())
            .orElseThrow(() -> new ResourceNotFoundException("Company","nit",r.getCompanyNit()));
        Product p = Product.builder()
            .code(r.getCode()).name(r.getName())
            .characteristics(r.getCharacteristics())
            .priceCop(r.getPriceCop()).priceUsd(r.getPriceUsd())
            .priceEur(r.getPriceEur()).priceGbp(r.getPriceGbp())
            .company(company).categories(fetchCategories(r.getCategoryIds())).build();
        return toDto(productRepo.save(p));
    }

    @Override @Transactional
    public ProductResponse update(Long id, ProductRequest r) {
        Product p = get(id);
        if (productRepo.existsByCodeAndIdNot(r.getCode(), id))
            throw new BusinessException("Product code already exists: " + r.getCode());
        Company company = companyRepo.findById(r.getCompanyNit())
            .orElseThrow(() -> new ResourceNotFoundException("Company","nit",r.getCompanyNit()));
        p.setCode(r.getCode()); p.setName(r.getName());
        p.setCharacteristics(r.getCharacteristics());
        p.setPriceCop(r.getPriceCop()); p.setPriceUsd(r.getPriceUsd());
        p.setPriceEur(r.getPriceEur()); p.setPriceGbp(r.getPriceGbp());
        p.setCompany(company); p.setCategories(fetchCategories(r.getCategoryIds()));
        return toDto(productRepo.save(p));
    }

    @Override @Transactional
    public void delete(Long id) {
        Product p = get(id); p.setActive(false); productRepo.save(p);
    }

    @Override public ProductResponse findById(Long id) { return toDto(get(id)); }

    @Override
    public PageResponse<ProductResponse> findAll(String search, Pageable p) {
        Page<Product> page = (search != null && !search.isBlank())
            ? productRepo.search(search, p) : productRepo.findAll(p);
        return PageResponse.from(page.map(this::toDto));
    }

    @Override
    public PageResponse<ProductResponse> findByCompany(String nit, Pageable p) {
        return PageResponse.from(productRepo.findByCompanyNit(nit, p).map(this::toDto));
    }

    private Product get(Long id) {
        return productRepo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product","id",id));
    }

    private List<Category> fetchCategories(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return Collections.emptyList();
        return ids.stream()
            .map(id -> categoryRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category","id",id)))
            .collect(Collectors.toList());
    }

    private ProductResponse toDto(Product p) {
        List<CategoryResponse> cats = p.getCategories() == null ? Collections.emptyList()
            : p.getCategories().stream()
                .map(c -> CategoryResponse.builder().id(c.getId()).name(c.getName()).description(c.getDescription()).build())
                .collect(Collectors.toList());
        return ProductResponse.builder()
            .id(p.getId()).code(p.getCode()).name(p.getName())
            .characteristics(p.getCharacteristics())
            .priceCop(p.getPriceCop()).priceUsd(p.getPriceUsd())
            .priceEur(p.getPriceEur()).priceGbp(p.getPriceGbp())
            .companyNit(p.getCompany().getNit()).companyName(p.getCompany().getName())
            .categories(cats).active(p.getActive()).createdAt(p.getCreatedAt()).build();
    }
}
