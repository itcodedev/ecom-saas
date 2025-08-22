package com.itcodetech.ecom.catalog.api.dto;

import java.util.List;
import java.util.UUID;

public class CatalogDtos {

    public record CategoryUpsert(
            String name,
            String parentSlug,
            Integer position,
            Boolean active
    ) {}

    public record ProductUpsert(
            String name,
            String description,
            String categorySlug,
            Boolean active,
            List<String> imageUrls
    ) {}

    public record VariantUpsert(
            String sku,
            Integer priceCents,
            Integer stockQty,
            String currency,
            Boolean active
    ) {}

    public record ProductView(
            UUID id, String name, String slug, String description,
            List<String> images,
            List<VariantView> variants
    ) {}

    public record VariantView(UUID id, String sku, Integer priceCents, String currency, Integer stockQty) {}
}
