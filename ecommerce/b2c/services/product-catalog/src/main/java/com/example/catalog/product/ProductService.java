package com.example.catalog.product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class ProductService {

    private final ProductRepository repository;

    ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public ProductResponse create(ProductRequest request) {
        Product product = from(request);
        return ProductResponse.from(repository.saveAndFlush(product));
    }

    @Transactional(readOnly = true)
    public ProductResponse get(UUID id) {
        return ProductResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> search(String query, String category, String brand,
                                        ProductStatus status, Pageable pageable) {
        return repository.findAll(ProductSpecifications.matches(query, category, brand, status), pageable)
                .map(ProductResponse::from);
    }

    public ProductResponse replace(UUID id, ProductRequest request) {
        Product product = find(id);
        product.replaceWith(from(request));
        return ProductResponse.from(repository.saveAndFlush(product));
    }

    public void delete(UUID id) {
        repository.delete(find(id));
    }

    private Product find(UUID id) {
        return repository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    private Product from(ProductRequest request) {
        Map<String, Object> attributes = request.attributes() == null
                ? new LinkedHashMap<>()
                : new LinkedHashMap<>(request.attributes());
        List<String> imageUrls = request.imageUrls() == null ? List.of() : List.copyOf(request.imageUrls());
        return new Product(
                UUID.randomUUID(), request.sku(), request.name(), request.description(), request.brand(),
                request.category(), request.price(), request.currency(),
                request.status() == null ? ProductStatus.DRAFT : request.status(),
                attributes, imageUrls);
    }
}
