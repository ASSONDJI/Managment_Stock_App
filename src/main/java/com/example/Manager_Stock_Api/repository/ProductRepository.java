package com.example.Manager_Stock_Api.repository;

import com.example.Manager_Stock_Api.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Recherche par tenant avec pagination
    Page<Product> findByTenantId(Long tenantId, Pageable pageable);

    // Alertes stock bas
    List<Product> findByTenantIdAndQuantityLessThanEqual(Long tenantId, Integer threshold);

    // Recherche par nom ou SKU
    @Query("SELECT p FROM Product p WHERE p.tenant.id = :tenantId AND " +
           "(LOWER(p.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(p.sku) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    List<Product> searchProducts(@Param("tenantId") Long tenantId,
                                @Param("searchTerm") String searchTerm);
}