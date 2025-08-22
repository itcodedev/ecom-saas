package com.itcodetech.ecom.catalog.repo;

import com.itcodetech.ecom.catalog.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {
    Optional<Product> findByTenantIdAndSlug(UUID tenantId, String slug);
    List<Product> findByTenantIdAndActiveTrue(UUID tenantId);
    List<Product> findByTenantIdAndCategoryIdAndActiveTrue(UUID tenantId, UUID categoryId);
}
