package com.itcodetech.ecom.api.records;

import com.itcodetech.ecom.auth.dto.AuthDtos;

import java.util.UUID;

public record RegisterTenantResponse(
        AuthDtos.TokenResponse tokens,
        UUID tenantId,
        String subdomain
) {}