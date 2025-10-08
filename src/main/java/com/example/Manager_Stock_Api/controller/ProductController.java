package com.example.Manager_Stock_Api.controller;

import com.example.Manager_Stock_Api.entity.Product;
import com.example.Manager_Stock_Api.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping
    public ResponseEntity<Page<Product>> getProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long tenantId) {
        Page<Product> products = productService.getProductsByTenant(tenantId, PageRequest.of(page, size));
        return ResponseEntity.ok(products);
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<Product>> getLowStockProducts(@RequestParam Long tenantId) {
        List<Product> lowStock = productService.getLowStockProducts(tenantId);
        return ResponseEntity.ok(lowStock);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Product>> searchProducts(
            @RequestParam Long tenantId,
            @RequestParam String searchTerm) {
        List<Product> products = productService.searchProducts(tenantId, searchTerm);
        return ResponseEntity.ok(products);
    }

    @PostMapping
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        Product saved = productService.saveProduct(product);
        return ResponseEntity.ok(saved);
    }
}