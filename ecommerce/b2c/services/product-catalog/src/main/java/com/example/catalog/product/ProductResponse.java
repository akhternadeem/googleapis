package com.example.catalog.product;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        String sku,
        String name,
        String description,
        String brand,
        String category,
        BigDecimal price,
        String currency,
        ProductStatus status,
        Map<String, Object> attributes,
        List<String> imageUrls,
        Instant createdAt,
        Instant updatedAt
) {
    static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(), product.getSku(), product.getName(), product.getDescription(),
                product.getBrand(), product.getCategory(), product.getPrice(), product.getCurrency(),
                product.getStatus(), product.getAttributes(), product.getImageUrls(),
                product.getCreatedAt(), product.getUpdatedAt());
    }
}
