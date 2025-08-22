package com.itcodetech.ecom.catalog.api;

import com.itcodetech.ecom.catalog.api.dto.CatalogDtos;
import com.itcodetech.ecom.catalog.api.support.SlugUtil;
import com.itcodetech.ecom.catalog.domain.*;
import com.itcodetech.ecom.catalog.repo.*;
import com.itcodetech.ecom.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CatalogService {

    private final CategoryRepository categories;
    private final ProductRepository products;
    private final VariantRepository variants;
    private final ImageRepository images;

    private UUID tenant() {
        var id = TenantContext.get();
        if (id == null) throw new IllegalStateException("Tenant não resolvido");
        return id;
    }

    /* Categorias */
    @Transactional
    public Category upsertCategory(CatalogDtos.CategoryUpsert dto) {
        var t = tenant();
        String slug = SlugUtil.slugify(dto.name());
        var existing = categories.findByTenantIdAndSlug(t, slug).orElse(null);
        Category c = existing != null ? existing : Category.builder().tenantId(t).slug(slug).build();
        c.setName(dto.name());
        if (dto.parentSlug() != null) {
            categories.findByTenantIdAndSlug(t, dto.parentSlug()).ifPresent(p -> c.setParentId(p.getId()));
        }
        if (dto.position() != null) c.setPosition(dto.position());
        if (dto.active() != null) c.setActive(dto.active());
        return categories.save(c);
    }

    /* Produtos */
    @Transactional
    public Product upsertProduct(CatalogDtos.ProductUpsert dto) {
        var t = tenant();
        String slug = SlugUtil.slugify(dto.name());
        var p = products.findByTenantIdAndSlug(t, slug).orElseGet(() ->
                Product.builder().tenantId(t).slug(slug).build());
        p.setName(dto.name());
        p.setDescription(dto.description());
        if (dto.active() != null) p.setActive(dto.active());
        if (dto.categorySlug() != null) {
            products.flush();
            Product finalP = p;
            categories.findByTenantIdAndSlug(t, dto.categorySlug()).ifPresent(cat -> finalP.setCategoryId(cat.getId()));
        }
        p = products.save(p);

        // imagens (simplificado: zera e recria)
        if (dto.imageUrls() != null) {
            images.findByTenantIdAndProductIdOrderByPositionAsc(t, p.getId())
                    .forEach(i -> images.deleteById(i.getId()));
            int pos = 0;
            for (String url : dto.imageUrls()) {
                images.save(ProductImage.builder().tenantId(t).productId(p.getId()).url(url).position(pos++).build());
            }
        }
        return p;
    }

    @Transactional
    public ProductVariant addVariant(UUID productId, CatalogDtos.VariantUpsert dto) {
        var t = tenant();
        var v = ProductVariant.builder()
                .tenantId(t).productId(productId)
                .sku(dto.sku()).priceCents(dto.priceCents())
                .currency(dto.currency() != null ? dto.currency() : "BRL")
                .stockQty(dto.stockQty() != null ? dto.stockQty() : 0)
                .active(dto.active() == null || dto.active())
                .build();
        return variants.save(v);
    }

    /* Storefront */
    @Transactional(readOnly = true)
    public List<CatalogDtos.ProductView> listProducts(String q, String categorySlug) {
        var t = tenant();
        List<Product> base;
        if (categorySlug != null && !categorySlug.isBlank()) {
            var cat = categories.findByTenantIdAndSlug(t, categorySlug).orElse(null);
            base = (cat != null) ? products.findByTenantIdAndCategoryIdAndActiveTrue(t, cat.getId())
                    : List.of();
        } else {
            base = products.findByTenantIdAndActiveTrue(t);
        }
        if (q != null && !q.isBlank()) {
            String qq = q.toLowerCase();
            base = base.stream().filter(p -> p.getName().toLowerCase().contains(qq) ||
                    (p.getDescription() != null && p.getDescription().toLowerCase().contains(qq))).toList();
        }

        List<CatalogDtos.ProductView> out = new ArrayList<>();
        for (var p : base) {
            var imgs = images.findByTenantIdAndProductIdOrderByPositionAsc(t, p.getId()).stream().map(ProductImage::getUrl).toList();
            var vars = variants.findByTenantIdAndProductIdAndActiveTrue(t, p.getId()).stream()
                    .map(v -> new CatalogDtos.VariantView(v.getId(), v.getSku(), v.getPriceCents(), v.getCurrency(), v.getStockQty()))
                    .toList();
            out.add(new CatalogDtos.ProductView(p.getId(), p.getName(), p.getSlug(), p.getDescription(), imgs, vars));
        }
        return out;
    }

    @Transactional(readOnly = true)
    public CatalogDtos.ProductView getBySlug(String slug) {
        var t = tenant();
        var p = products.findByTenantIdAndSlug(t, slug).orElseThrow();
        var imgs = images.findByTenantIdAndProductIdOrderByPositionAsc(t, p.getId()).stream().map(ProductImage::getUrl).toList();
        var vars = variants.findByTenantIdAndProductIdAndActiveTrue(t, p.getId()).stream()
                .map(v -> new CatalogDtos.VariantView(v.getId(), v.getSku(), v.getPriceCents(), v.getCurrency(), v.getStockQty()))
                .toList();
        return new CatalogDtos.ProductView(p.getId(), p.getName(), p.getSlug(), p.getDescription(), imgs, vars);
    }
}
