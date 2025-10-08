package com.example.Manager_Stock_Api.entity;

import com.example.Manager_Stock_Api.enums.SubscriptionPlan;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "tenants")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Tenant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String companyName;

    @Enumerated(EnumType.STRING)
    private SubscriptionPlan subscriptionPlan = SubscriptionPlan.TRIAL;

    @Column(nullable = false)
    private boolean active = true;

    // Dates d'abonnement
    @CreationTimestamp
    private LocalDateTime createdAt;

    private LocalDateTime trialStartDate;
    private LocalDateTime trialEndDate;
    private LocalDateTime subscriptionStartDate;
    private LocalDateTime subscriptionEndDate;

    // Limites par abonnement
    private Integer maxUsers = 1;
    private Integer maxProducts = 50;
    private Integer maxCustomers = 100;
    private Integer maxInvoicesPerMonth = 50;
    private boolean advancedReporting = false;
    private boolean apiAccess = false;
    private boolean prioritySupport = false;

    @OneToMany(mappedBy = "tenant", cascade = CascadeType.ALL)
    private List<User> users;

    @OneToMany(mappedBy = "tenant")
    private List<Product> products;

    @OneToMany(mappedBy = "tenant")
    private List<Customer> customers;

    @OneToMany(mappedBy = "tenant")
    private List<Invoice> invoices;

    // Méthodes utilitaires
    public boolean isTrialActive() {
        if (trialEndDate == null) return false;
        return LocalDateTime.now().isBefore(trialEndDate) && subscriptionPlan == SubscriptionPlan.TRIAL;
    }

    public boolean isSubscriptionActive() {
        if (subscriptionEndDate == null) return false;
        return LocalDateTime.now().isBefore(subscriptionEndDate);
    }

    public boolean hasFeatureAccess(String feature) {
        return switch (feature) {
            case "ADVANCED_REPORTING" -> advancedReporting;
            case "API_ACCESS" -> apiAccess;
            case "PRIORITY_SUPPORT" -> prioritySupport;
            default -> true; // Fonctionnalités de base toujours accessibles
        };
    }
}