package com.example.Manager_Stock_Api.repository;

import com.example.Manager_Stock_Api.entity.Order;
import com.example.Manager_Stock_Api.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByTenantId(Long tenantId);

    List<Order> findByTenantIdOrderByCreatedAtDesc(Long tenantId);

    List<Order> findByTenantIdAndStatus(Long tenantId, OrderStatus status);

    List<Order> findByTenantIdAndStatusAndRequestedByIdNot(Long tenantId, OrderStatus status, Long requestedById);

    List<Order> findByRequestedByIdOrderByCreatedAtDesc(Long userId);

    List<Order> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
}