package com.example.Manager_Stock_Api.service;

import com.example.Manager_Stock_Api.entity.Invoice;
import com.example.Manager_Stock_Api.entity.Product;
import com.example.Manager_Stock_Api.entity.Tenant;
import com.example.Manager_Stock_Api.enums.InvoiceStatus;
import com.example.Manager_Stock_Api.repository.InvoiceRepository;
import com.example.Manager_Stock_Api.repository.ProductRepository;
import com.example.Manager_Stock_Api.repository.TenantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class AlertSchedulerService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private NotificationService notificationService;

    // Check for low stock every hour
    @Scheduled(fixedRate = 3600000) // 1 hour in milliseconds
    public void checkLowStockAlerts() {
        List<Tenant> tenants = tenantRepository.findAll();

        for (Tenant tenant : tenants) {
            List<Product> lowStockProducts = productRepository.findByTenantIdAndQuantityLessThanEqual(
                tenant.getId(), 10); // Default threshold of 10

            for (Product product : lowStockProducts) {
                // Check if we already sent an alert recently (implement logic to avoid spam)
                if (shouldSendLowStockAlert(product)) {
                    notificationService.createLowStockAlert(
                        tenant,
                        product.getId(),
                        product.getName(),
                        product.getQuantity(),
                        product.getMinStockThreshold() != null ? product.getMinStockThreshold() : 10,
                        null // System generated, no specific user
                    );
                }
            }
        }
    }

    // Check for overdue invoices daily at 9 AM
    @Scheduled(cron = "0 0 9 * * ?") // Every day at 9 AM
    public void checkOverdueInvoices() {
        LocalDate today = LocalDate.now();
        List<Tenant> tenants = tenantRepository.findAll();

        for (Tenant tenant : tenants) {
            List<Invoice> overdueInvoices = invoiceRepository.findByTenantIdAndDueDateBeforeAndStatusNot(
                tenant.getId(), today, InvoiceStatus.PAID);

            for (Invoice invoice : overdueInvoices) {
                // Check if we already sent an alert recently
                if (shouldSendOverdueAlert(invoice)) {
                    notificationService.createOverdueInvoiceAlert(
                        tenant,
                        invoice.getId(),
                        invoice.getInvoiceNumber(),
                        invoice.getAmount().toString(),
                        invoice.getDueDate().toString(),
                        invoice.getCustomer().getEmail(),
                        null // System generated
                    );
                }
            }
        }
    }

    // Check for trial expiration 3 days before
    @Scheduled(cron = "0 0 8 * * ?") // Every day at 8 AM
    public void checkTrialExpiration() {
        LocalDate threeDaysFromNow = LocalDate.now().plusDays(3);
        List<Tenant> tenants = tenantRepository.findAll();

        for (Tenant tenant : tenants) {
            if (tenant.getTrialEndDate() != null &&
                tenant.getTrialEndDate().toLocalDate().equals(threeDaysFromNow)) {
                // Send trial expiration warning
                sendTrialExpirationAlert(tenant);
            }
        }
    }

    // Check for subscription expiration 7 days before
    @Scheduled(cron = "0 0 8 * * ?") // Every day at 8 AM
    public void checkSubscriptionExpiration() {
        LocalDate sevenDaysFromNow = LocalDate.now().plusDays(7);
        List<Tenant> tenants = tenantRepository.findAll();

        for (Tenant tenant : tenants) {
            if (tenant.getSubscriptionEndDate() != null &&
                tenant.getSubscriptionEndDate().toLocalDate().equals(sevenDaysFromNow)) {
                // Send subscription expiration warning
                sendSubscriptionExpirationAlert(tenant);
            }
        }
    }

    // Send pending notifications every 5 minutes
    @Scheduled(fixedRate = 300000) // 5 minutes
    public void processPendingNotifications() {
        notificationService.sendPendingNotifications();
    }

    private boolean shouldSendLowStockAlert(Product product) {
        // Implement logic to avoid sending alerts too frequently
        // For example, check if alert was sent in the last 24 hours
        // This would require additional fields in Product entity or a separate tracking table
        return true; // For now, always send
    }

    private boolean shouldSendOverdueAlert(Invoice invoice) {
        // Implement logic to avoid spamming customers
        // For example, send reminders every 7 days after due date
        return true; // For now, always send
    }

    private void sendTrialExpirationAlert(Tenant tenant) {
        // Implementation for trial expiration alerts
        // This would create notifications for tenant admins
    }

    private void sendSubscriptionExpirationAlert(Tenant tenant) {
        // Implementation for subscription expiration alerts
        // This would create notifications for tenant admins
    }
}