package com.itcodetech.ecom.api.controllers;


import com.itcodetech.ecom.catalog.api.CatalogService;
import com.itcodetech.ecom.catalog.api.dto.CatalogDtos;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/storefront")
@RequiredArgsConstructor
public class StorefrontController {
    private final CatalogService svc;

    @GetMapping("/products")
    public ResponseEntity<List<CatalogDtos.ProductView>> list(@RequestParam(required = false) String q,
                                                              @RequestParam(required = false, name = "category") String categorySlug) {
        return ResponseEntity.ok(svc.listProducts(q, categorySlug));
    }

    @GetMapping("/products/{slug}")
    public ResponseEntity<CatalogDtos.ProductView> get(@PathVariable String slug) {
        return ResponseEntity.ok(svc.getBySlug(slug));
    }
}

