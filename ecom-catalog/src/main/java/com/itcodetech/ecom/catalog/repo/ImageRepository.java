package com.itcodetech.ecom.catalog.repo;

import com.itcodetech.ecom.catalog.domain.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ImageRepository extends JpaRepository<ProductImage, UUID> {
    List<ProductImage> findByTenantIdAndProductIdOrderByPositionAsc(UUID tenantId, UUID productId);
}
