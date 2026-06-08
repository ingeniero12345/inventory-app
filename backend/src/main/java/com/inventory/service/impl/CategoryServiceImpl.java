package com.inventory.service.impl;

import com.inventory.dto.response.CategoryResponse;
import com.inventory.repository.CategoryRepository;
import com.inventory.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service @RequiredArgsConstructor @Transactional(readOnly = true)
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository repo;

    @Override
    public List<CategoryResponse> findAll() {
        return repo.findAll().stream()
            .map(c -> CategoryResponse.builder()
                .id(c.getId()).name(c.getName()).description(c.getDescription()).build())
            .collect(Collectors.toList());
    }
}
