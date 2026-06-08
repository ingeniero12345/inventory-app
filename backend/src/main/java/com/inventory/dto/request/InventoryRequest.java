package com.inventory.dto.request;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data public class InventoryRequest {
    @NotNull private Long productId;
    @NotBlank private String companyNit;
    @NotNull @Min(0) private Integer quantity;
    @Min(0) private Integer minStock;
}
