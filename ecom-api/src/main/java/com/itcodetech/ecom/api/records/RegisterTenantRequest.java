package com.itcodetech.ecom.api.records;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RegisterTenantRequest(
        @NotBlank String name,
        @Email String email,
        @NotBlank String password,
        @NotBlank String storeName,
        @NotBlank String subdomain,
        String planCode
) {}