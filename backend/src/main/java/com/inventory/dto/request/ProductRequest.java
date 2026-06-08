package com.inventory.dto.request;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data public class ProductRequest {
    @NotBlank @Size(max=50) private String code;
    @NotBlank @Size(max=200) private String name;
    private String characteristics;
    @NotNull @DecimalMin("0.01") private BigDecimal priceCop;
    private BigDecimal priceUsd;
    private BigDecimal priceEur;
    private BigDecimal priceGbp;
    @NotBlank private String companyNit;
    private List<Long> categoryIds;
}
