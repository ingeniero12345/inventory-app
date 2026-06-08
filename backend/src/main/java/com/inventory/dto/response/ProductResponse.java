package com.inventory.dto.response;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ProductResponse {
    private Long id;
    private String code;
    private String name;
    private String characteristics;
    private BigDecimal priceCop;
    private BigDecimal priceUsd;
    private BigDecimal priceEur;
    private BigDecimal priceGbp;
    private String companyNit;
    private String companyName;
    private List<CategoryResponse> categories;
    private Boolean active;
    private LocalDateTime createdAt;
}
