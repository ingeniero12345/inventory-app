package com.inventory.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.*;
import io.swagger.v3.oas.annotations.info.*;
import io.swagger.v3.oas.annotations.security.*;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info=@Info(title="Inventory API",version="1.0.0",
    description="Inventory Management System REST API",
    contact=@Contact(name="Admin",email="admin@inventory.com")))
@SecurityScheme(name="bearerAuth",description="JWT",scheme="bearer",
    type=SecuritySchemeType.HTTP,bearerFormat="JWT",in=SecuritySchemeIn.HEADER)
public class OpenApiConfig {}
