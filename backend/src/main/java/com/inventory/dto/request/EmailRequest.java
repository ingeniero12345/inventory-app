package com.inventory.dto.request;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data public class EmailRequest {
    @NotBlank @Email private String to;
    @NotBlank private String subject;
    private String body;
    private String companyNit;
}
