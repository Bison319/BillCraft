package com.billcraft.service;

import com.billcraft.domain.entity.Product;
import com.billcraft.dto.ProductRequest;
import com.billcraft.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public Product create(ProductRequest req) {
        Product p = Product.builder()
                .productName(req.getProductName())
                .category(req.getCategory())
                .unitPrice(req.getUnitPrice())
                .gstPercentage(req.getGstPercentage())
                .stockQuantity(req.getStockQuantity())
                .active(true)
                .build();
        return productRepository.save(p);
    }

    public Product getById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
    }

    public Page<Product> search(String name, String category, Pageable pageable) {
        return productRepository.search(name, category, pageable);
    }

    public List<Product> getAll() {
        return productRepository.findByActiveTrue();
    }

    public Product update(Long id, ProductRequest req) {
        Product p = getById(id);
        p.setProductName(req.getProductName());
        p.setCategory(req.getCategory());
        p.setUnitPrice(req.getUnitPrice());
        p.setGstPercentage(req.getGstPercentage());
        p.setStockQuantity(req.getStockQuantity());
        return productRepository.save(p);
    }

    public Product updateStock(Long id, int quantity) {
        Product p = getById(id);
        p.setStockQuantity(p.getStockQuantity() + quantity);
        return productRepository.save(p);
    }

    public void delete(Long id) {
        Product p = getById(id);
        p.setActive(false);
        productRepository.save(p);
    }
}
