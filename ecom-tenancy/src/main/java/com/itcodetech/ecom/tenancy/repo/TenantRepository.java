package com.itcodetech.ecom.tenancy.repo;

import com.itcodetech.ecom.tenancy.domain.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TenantRepository extends JpaRepository<Tenant, UUID> {
    Optional<Tenant> findBySubdomain(String subdomain);
    Optional<Tenant> findByCustomDomain(String customDomain);
}
