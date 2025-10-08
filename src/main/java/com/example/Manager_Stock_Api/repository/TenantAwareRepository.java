package com.example.Manager_Stock_Api.repository;

import com.example.Manager_Stock_Api.config.TenantContext;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.jpa.repository.support.JpaEntityInformation;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

import java.io.Serializable;
import java.util.List;

@NoRepositoryBean
public class TenantAwareRepository<T, ID extends Serializable> extends SimpleJpaRepository<T, ID> {

    @PersistenceContext
    private EntityManager entityManager;

    public TenantAwareRepository(JpaEntityInformation<T, ?> entityInformation, EntityManager entityManager) {
        super(entityInformation, entityManager);
        this.entityManager = entityManager;
    }

    @Override
    public List<T> findAll() {
        Long tenantId = TenantContext.getCurrentTenant();
        if (tenantId != null) {
            // Add tenant filter logic here if needed
            // For now, repositories have explicit tenant filtering
        }
        return super.findAll();
    }
}