package com.example.Manager_Stock_Api.service;

import com.example.Manager_Stock_Api.entity.Invoice;
import com.example.Manager_Stock_Api.repository.InvoiceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class InvoiceService {

    @Autowired
    private InvoiceRepository invoiceRepository;

    public BigDecimal getRevenueByPeriod(Long tenantId, LocalDate startDate, LocalDate endDate) {
        return invoiceRepository.getRevenueByPeriod(tenantId, startDate, endDate);
    }

    public List<Invoice> getOverdueInvoices(Long tenantId) {
        return invoiceRepository.findByTenantIdAndDueDateBeforeAndStatusNot(
            tenantId, LocalDate.now(), com.example.Manager_Stock_Api.enums.InvoiceStatus.PAID);
    }

    public Invoice saveInvoice(Invoice invoice) {
        return invoiceRepository.save(invoice);
    }
}