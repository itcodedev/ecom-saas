package com.itcodetech.ecom.api.controllers;


import com.itcodetech.ecom.catalog.api.CatalogService;
import com.itcodetech.ecom.catalog.api.dto.CatalogDtos;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/catalog")
@RequiredArgsConstructor
public class AdminCatalogController {
    private final CatalogService svc;

    @PostMapping("/categories")
    public ResponseEntity<?> upsertCategory(@Valid @RequestBody CatalogDtos.CategoryUpsert dto) {
        return ResponseEntity.ok(svc.upsertCategory(dto));
    }

    @PostMapping("/products")
    public ResponseEntity<?> upsertProduct(@Valid @RequestBody CatalogDtos.ProductUpsert dto) {
        return ResponseEntity.ok(svc.upsertProduct(dto));
    }

    @PostMapping("/products/{productId}/variants")
    public ResponseEntity<?> addVariant(@PathVariable UUID productId, @Valid @RequestBody CatalogDtos.VariantUpsert dto) {
        return ResponseEntity.ok(svc.addVariant(productId, dto));
    }
}

