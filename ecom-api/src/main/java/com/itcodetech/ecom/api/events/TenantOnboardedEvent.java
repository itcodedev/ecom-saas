package com.itcodetech.ecom.api.events;

public record TenantOnboardedEvent(String email, String name, String storeName, String subdomain) {}
