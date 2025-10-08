package com.example.Manager_Stock_Api.service;

import com.example.Manager_Stock_Api.entity.Notification;
import com.example.Manager_Stock_Api.entity.Tenant;
import com.example.Manager_Stock_Api.entity.User;
import com.example.Manager_Stock_Api.enums.NotificationChannel;
import com.example.Manager_Stock_Api.enums.NotificationStatus;
import com.example.Manager_Stock_Api.enums.NotificationType;
import com.example.Manager_Stock_Api.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private EmailService emailService;

    public Notification createNotification(NotificationType type, NotificationChannel channel,
                                         String recipientEmail, String subject, String message,
                                         Tenant tenant, User createdBy, Long referenceId, String referenceType) {
        Notification notification = new Notification();
        notification.setType(type);
        notification.setChannel(channel);
        notification.setRecipientEmail(recipientEmail);
        notification.setSubject(subject);
        notification.setMessage(message);
        notification.setStatus(NotificationStatus.PENDING);
        notification.setTenant(tenant);
        notification.setCreatedBy(createdBy);
        notification.setReferenceId(referenceId);
        notification.setReferenceType(referenceType);

        return notificationRepository.save(notification);
    }

    public Notification createNotificationWithTemplate(NotificationType type, Tenant tenant,
                                                     User recipient, Map<String, Object> templateData,
                                                     Long referenceId, String referenceType, User createdBy) {
        String subject = getDefaultSubject(type);
        String message = emailService.processTemplate(type, tenant, templateData);

        return createNotification(type, NotificationChannel.EMAIL, recipient.getEmail(),
                                subject, message, tenant, createdBy, referenceId, referenceType);
    }

    @Async
    public void sendNotification(Notification notification) {
        if (notification.getChannel() == NotificationChannel.EMAIL) {
            emailService.sendEmail(notification);
            notificationRepository.save(notification);
        }
        // Add other channels (SMS, PUSH) here later
    }

    public void sendPendingNotifications() {
        List<Notification> pendingNotifications = notificationRepository.findByStatus(NotificationStatus.PENDING);

        for (Notification notification : pendingNotifications) {
            // Check if it's time to retry
            if (notification.getNextRetryAt() != null &&
                notification.getNextRetryAt().isAfter(java.time.LocalDateTime.now())) {
                continue; // Skip, not time yet
            }

            sendNotification(notification);
        }
    }

    public List<Notification> getNotificationsForTenant(Long tenantId) {
        return notificationRepository.findByTenantIdOrderByCreatedAtDesc(tenantId);
    }

    public List<Notification> getNotificationsForUser(Long tenantId, Long userId) {
        return notificationRepository.findByTenantIdAndCreatedByIdOrderByCreatedAtDesc(tenantId, userId);
    }

    private String getDefaultSubject(NotificationType type) {
        switch (type) {
            case LOW_STOCK_ALERT:
                return "Alerte Stock Bas";
            case OVERDUE_INVOICE_ALERT:
                return "Facture en Retard";
            case ORDER_APPROVAL_REQUEST:
                return "Demande d'Approbation Commande";
            case ORDER_APPROVED:
                return "Commande Approuvée";
            case ORDER_REJECTED:
                return "Commande Rejetée";
            case TRIAL_EXPIRING:
                return "Votre Période d'Essai Expire Bientôt";
            case SUBSCRIPTION_EXPIRING:
                return "Votre Abonnement Expire Bientôt";
            case WELCOME_MESSAGE:
                return "Bienvenue sur PME Manager";
            case PASSWORD_RESET:
                return "Réinitialisation de votre mot de passe";
            case INVOICE_SENT:
                return "Nouvelle Facture";
            default:
                return "Notification PME Manager";
        }
    }

    // Alert methods for automated notifications
    public void createLowStockAlert(Tenant tenant, Long productId, String productName,
                                  Integer currentQuantity, Integer minThreshold, User createdBy) {
        Map<String, Object> templateData = Map.of(
            "productName", productName,
            "currentQuantity", currentQuantity.toString(),
            "minThreshold", minThreshold.toString()
        );

        // Notify all users with ADMIN or MANAGER role in the tenant
        List<User> managers = getTenantManagers(tenant.getId());
        for (User manager : managers) {
            createNotificationWithTemplate(NotificationType.LOW_STOCK_ALERT, tenant, manager,
                                         templateData, productId, "PRODUCT", createdBy);
        }
    }

    public void createOverdueInvoiceAlert(Tenant tenant, Long invoiceId, String invoiceNumber,
                                        String amount, String dueDate, String customerEmail, User createdBy) {
        Map<String, Object> templateData = Map.of(
            "invoiceNumber", invoiceNumber,
            "amount", amount,
            "dueDate", dueDate,
            "companyName", tenant.getCompanyName()
        );

        // Create notification for customer
        Notification customerNotification = createNotification(
            NotificationType.OVERDUE_INVOICE_ALERT, NotificationChannel.EMAIL,
            customerEmail, "Rappel : Facture " + invoiceNumber + " en retard",
            emailService.processTemplate(NotificationType.OVERDUE_INVOICE_ALERT, tenant, templateData),
            tenant, createdBy, invoiceId, "INVOICE"
        );

        // Also notify internal users
        List<User> managers = getTenantManagers(tenant.getId());
        for (User manager : managers) {
            createNotificationWithTemplate(NotificationType.OVERDUE_INVOICE_ALERT, tenant, manager,
                                         templateData, invoiceId, "INVOICE", createdBy);
        }
    }

    private List<User> getTenantManagers(Long tenantId) {
        // This would need a custom repository method
        // For now, return empty list - implement when UserRepository is extended
        return List.of();
    }
}