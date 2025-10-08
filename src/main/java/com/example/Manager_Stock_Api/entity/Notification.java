package com.example.Manager_Stock_Api.entity;

import com.example.Manager_Stock_Api.enums.NotificationChannel;
import com.example.Manager_Stock_Api.enums.NotificationStatus;
import com.example.Manager_Stock_Api.enums.NotificationType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private NotificationType type;

    @Enumerated(EnumType.STRING)
    private NotificationChannel channel;

    @Enumerated(EnumType.STRING)
    private NotificationStatus status = NotificationStatus.PENDING;

    private String recipientEmail;
    private String recipientPhone;
    private String subject;
    private String message;

    // Données JSON pour les paramètres du template
    @Column(columnDefinition = "TEXT")
    private String templateData;

    // Référence à l'entité concernée (product_id, invoice_id, etc.)
    private Long referenceId;
    private String referenceType; // "PRODUCT", "INVOICE", "ORDER", etc.

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id")
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @CreationTimestamp
    private LocalDateTime createdAt;

    private LocalDateTime sentAt;
    private String errorMessage;

    // Nombre de tentatives d'envoi
    private Integer retryCount = 0;
    private LocalDateTime nextRetryAt;
}