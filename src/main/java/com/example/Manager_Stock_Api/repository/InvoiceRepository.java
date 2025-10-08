package com.example.Manager_Stock_Api.repository;

import com.example.Manager_Stock_Api.entity.Invoice;
import com.example.Manager_Stock_Api.enums.InvoiceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    // Chiffre d'affaires par période
    @Query("SELECT SUM(i.amount) FROM Invoice i WHERE i.tenant.id = :tenantId " +
           "AND i.issueDate BETWEEN :startDate AND :endDate AND i.status = 'PAID'")
    BigDecimal getRevenueByPeriod(@Param("tenantId") Long tenantId,
                                 @Param("startDate") LocalDate startDate,
                                 @Param("endDate") LocalDate endDate);

    // Factures en retard
    List<Invoice> findByTenantIdAndDueDateBeforeAndStatusNot(
        Long tenantId, LocalDate dueDate, InvoiceStatus status);
}