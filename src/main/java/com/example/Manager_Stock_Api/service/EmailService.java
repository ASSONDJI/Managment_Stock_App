package com.example.Manager_Stock_Api.service;

import com.example.Manager_Stock_Api.entity.EmailTemplate;
import com.example.Manager_Stock_Api.entity.Notification;
import com.example.Manager_Stock_Api.entity.Tenant;
import com.example.Manager_Stock_Api.enums.NotificationStatus;
import com.example.Manager_Stock_Api.enums.NotificationType;
import com.example.Manager_Stock_Api.repository.EmailTemplateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.util.Map;
import java.util.Optional;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private TemplateEngine templateEngine;

    @Autowired
    private EmailTemplateRepository emailTemplateRepository;

    public void sendEmail(Notification notification) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(notification.getRecipientEmail());
            helper.setSubject(notification.getSubject());

            // Use HTML content if available, otherwise plain text
            if (notification.getMessage().contains("<html>") || notification.getMessage().contains("<body>")) {
                helper.setText(notification.getMessage(), true);
            } else {
                helper.setText(notification.getMessage(), false);
            }

            mailSender.send(message);

            // Update notification status
            notification.setStatus(NotificationStatus.SENT);
            notification.setSentAt(java.time.LocalDateTime.now());

        } catch (MessagingException e) {
            notification.setStatus(NotificationStatus.FAILED);
            notification.setErrorMessage(e.getMessage());
            notification.setRetryCount(notification.getRetryCount() + 1);

            // Schedule retry if under max retries
            if (notification.getRetryCount() < 3) {
                notification.setNextRetryAt(java.time.LocalDateTime.now().plusMinutes(5 * notification.getRetryCount()));
            }
        }
    }

    public String processTemplate(NotificationType type, Tenant tenant, Map<String, Object> variables) {
        Optional<EmailTemplate> templateOpt = emailTemplateRepository.findByTypeAndTenantIdAndActive(type, tenant.getId(), true);

        if (templateOpt.isPresent()) {
            EmailTemplate template = templateOpt.get();
            Context context = new Context();
            context.setVariables(variables);

            return templateEngine.process(template.getHtmlContent(), context);
        }

        // Return default template if no custom template found
        return getDefaultTemplate(type, variables);
    }

    private String getDefaultTemplate(NotificationType type, Map<String, Object> variables) {
        switch (type) {
            case LOW_STOCK_ALERT:
                return String.format(
                    "<html><body><h2>Alerte Stock Bas</h2><p>Le produit <strong>%s</strong> a un stock faible.</p><p>Quantité actuelle: %s</p><p>Seuil minimum: %s</p></body></html>",
                    variables.get("productName"), variables.get("currentQuantity"), variables.get("minThreshold")
                );

            case OVERDUE_INVOICE_ALERT:
                return String.format(
                    "<html><body><h2>Rappel de Facture</h2><p>La facture %s d'un montant de %s€ est en retard.</p><p>Date d'échéance: %s</p></body></html>",
                    variables.get("invoiceNumber"), variables.get("amount"), variables.get("dueDate")
                );

            default:
                return "<html><body><h2>Notification</h2><p>Vous avez une nouvelle notification.</p></body></html>";
        }
    }

    public EmailTemplate createOrUpdateTemplate(NotificationType type, String name, String subject,
                                              String htmlContent, String textContent, Tenant tenant, Long userId) {
        Optional<EmailTemplate> existing = emailTemplateRepository.findByTypeAndTenantIdAndActive(type, tenant.getId(), true);

        EmailTemplate template;
        if (existing.isPresent()) {
            template = existing.get();
            template.setSubject(subject);
            template.setHtmlContent(htmlContent);
            template.setTextContent(textContent);
        } else {
            template = new EmailTemplate();
            template.setType(type);
            template.setName(name);
            template.setSubject(subject);
            template.setHtmlContent(htmlContent);
            template.setTextContent(textContent);
            template.setTenant(tenant);
            // Note: User reference will be set by service layer
        }

        return emailTemplateRepository.save(template);
    }
}