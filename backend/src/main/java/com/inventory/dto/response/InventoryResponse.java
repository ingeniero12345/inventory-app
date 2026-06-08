package com.inventory.dto.response;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class InventoryResponse {
    private Long id;
    private Long productId;
    private String productCode;
    private String productName;
    private BigDecimal productPriceCop;
    private BigDecimal productPriceUsd;
    private String companyNit;
    private String companyName;
    private Integer quantity;
    private Integer minStock;
    private Boolean lowStock;
    private LocalDateTime updatedAt;
}
