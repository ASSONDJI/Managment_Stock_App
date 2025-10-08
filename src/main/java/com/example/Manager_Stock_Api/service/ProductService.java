package com.example.Manager_Stock_Api.service;

import com.example.Manager_Stock_Api.entity.Product;
import com.example.Manager_Stock_Api.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    public Page<Product> getProductsByTenant(Long tenantId, Pageable pageable) {
        return productRepository.findByTenantId(tenantId, pageable);
    }

    public List<Product> getLowStockProducts(Long tenantId) {
        return productRepository.findByTenantIdAndQuantityLessThanEqual(tenantId, 10); // Default threshold
    }

    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    public List<Product> searchProducts(Long tenantId, String searchTerm) {
        return productRepository.searchProducts(tenantId, searchTerm);
    }
}