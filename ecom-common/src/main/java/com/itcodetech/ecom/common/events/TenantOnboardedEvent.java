package com.itcodetech.ecom.common.events;

public record TenantOnboardedEvent(
        String email, String name, String storeName, String subdomain
) {}

