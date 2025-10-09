package com.example.Manager_Stock_Api.repository;

import com.example.Manager_Stock_Api.entity.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TenantRepository extends JpaRepository<Tenant, Long> {
    Tenant findByCompanyName(String companyName);
}