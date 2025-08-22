package com.itcodetech.ecom.catalog.repo;

import com.itcodetech.ecom.catalog.domain.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface VariantRepository extends JpaRepository<ProductVariant, UUID> {
    List<ProductVariant> findByTenantIdAndProductIdAndActiveTrue(UUID tenantId, UUID productId);
}