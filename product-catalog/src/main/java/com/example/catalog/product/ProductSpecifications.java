package com.example.catalog.product;

import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

final class ProductSpecifications {

    private ProductSpecifications() {
    }

    static Specification<Product> matches(String query, String category, String brand, ProductStatus status) {
        Specification<Product> specification = (root, criteriaQuery, builder) -> builder.conjunction();
        if (query != null && !query.isBlank()) {
            String escaped = query.toLowerCase(Locale.ROOT)
                    .replace("\\", "\\\\")
                    .replace("%", "\\%")
                    .replace("_", "\\_");
            String pattern = "%" + escaped + "%";
            specification = specification.and((root, criteriaQuery, builder) -> builder.or(
                    builder.like(builder.lower(root.get("name")), pattern, '\\'),
                    builder.like(builder.lower(root.get("description")), pattern, '\\'),
                    builder.like(builder.lower(root.get("sku")), pattern, '\\')));
        }
        if (category != null && !category.isBlank()) {
            specification = specification.and((root, criteriaQuery, builder) ->
                    builder.equal(builder.lower(root.get("category")), category.toLowerCase(Locale.ROOT)));
        }
        if (brand != null && !brand.isBlank()) {
            specification = specification.and((root, criteriaQuery, builder) ->
                    builder.equal(builder.lower(root.get("brand")), brand.toLowerCase(Locale.ROOT)));
        }
        if (status != null) {
            specification = specification.and((root, criteriaQuery, builder) ->
                    builder.equal(root.get("status"), status));
        }
        return specification;
    }
}
