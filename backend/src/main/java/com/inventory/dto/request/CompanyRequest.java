package com.inventory.dto.request;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data public class CompanyRequest {
    @NotBlank @Size(max=20) private String nit;
    @NotBlank @Size(max=200) private String name;
    @Size(max=300) private String address;
    @Size(max=20) private String phone;
}
