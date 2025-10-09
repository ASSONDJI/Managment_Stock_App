package com.example.Manager_Stock_Api.service;

import com.example.Manager_Stock_Api.entity.Tenant;
import com.example.Manager_Stock_Api.enums.SubscriptionPlan;
import com.example.Manager_Stock_Api.repository.TenantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@Transactional
public class SubscriptionService {

    @Autowired
    private TenantRepository tenantRepository;

    private static final int TRIAL_DAYS = 14;

    // Limites par plan d'abonnement
    private static final Map<SubscriptionPlan, SubscriptionLimits> PLAN_LIMITS = new HashMap<>();

    static {
        PLAN_LIMITS.put(SubscriptionPlan.TRIAL, new SubscriptionLimits(1, 10, 25, 10, false, false, false));
        PLAN_LIMITS.put(SubscriptionPlan.BASIC, new SubscriptionLimits(3, 100, 500, 100, false, false, false));
        PLAN_LIMITS.put(SubscriptionPlan.PREMIUM, new SubscriptionLimits(10, 1000, 5000, 1000, true, false, false));
        PLAN_LIMITS.put(SubscriptionPlan.ENTERPRISE, new SubscriptionLimits(50, -1, -1, -1, true, true, true));
    }

    public Tenant createTenantWithTrial(String companyName) {
        // Check if tenant with this company name already exists
        Tenant existingTenant = tenantRepository.findByCompanyName(companyName);
        if (existingTenant != null) {
            throw new RuntimeException("A tenant with company name '" + companyName + "' already exists.");
        }

        Tenant tenant = new Tenant();
        tenant.setCompanyName(companyName);
        tenant.setSubscriptionPlan(SubscriptionPlan.TRIAL);
        tenant.setActive(true);

        // Configurer la période d'essai
        LocalDateTime now = LocalDateTime.now();
        tenant.setTrialStartDate(now);
        tenant.setTrialEndDate(now.plusDays(TRIAL_DAYS));

        // Appliquer les limites du plan d'essai
        applyPlanLimits(tenant, SubscriptionPlan.TRIAL);

        return tenantRepository.save(tenant);
    }

    public void upgradeSubscription(Long tenantId, SubscriptionPlan newPlan) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new RuntimeException("Tenant not found"));

        tenant.setSubscriptionPlan(newPlan);
        tenant.setSubscriptionStartDate(LocalDateTime.now());

        // Définir la date de fin selon le plan (simplifié - en production utiliser des périodes réelles)
        switch (newPlan) {
            case BASIC -> tenant.setSubscriptionEndDate(LocalDateTime.now().plusMonths(1));
            case PREMIUM -> tenant.setSubscriptionEndDate(LocalDateTime.now().plusMonths(1));
            case ENTERPRISE -> tenant.setSubscriptionEndDate(LocalDateTime.now().plusYears(1));
        }

        applyPlanLimits(tenant, newPlan);
        tenantRepository.save(tenant);
    }

    public boolean checkFeatureAccess(Long tenantId, String feature) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new RuntimeException("Tenant not found"));

        return tenant.hasFeatureAccess(feature);
    }

    public boolean checkLimit(Long tenantId, String resource, int currentCount) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new RuntimeException("Tenant not found"));

        return switch (resource) {
            case "USERS" -> tenant.getMaxUsers() == -1 || currentCount < tenant.getMaxUsers();
            case "PRODUCTS" -> tenant.getMaxProducts() == -1 || currentCount < tenant.getMaxProducts();
            case "CUSTOMERS" -> tenant.getMaxCustomers() == -1 || currentCount < tenant.getMaxCustomers();
            case "INVOICES_PER_MONTH" -> tenant.getMaxInvoicesPerMonth() == -1 || currentCount < tenant.getMaxInvoicesPerMonth();
            default -> true;
        };
    }

    public SubscriptionStatus getSubscriptionStatus(Long tenantId) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new RuntimeException("Tenant not found"));

        boolean isActive = tenant.isTrialActive() || tenant.isSubscriptionActive();

        return new SubscriptionStatus(
                tenant.getSubscriptionPlan(),
                isActive,
                tenant.getTrialEndDate(),
                tenant.getSubscriptionEndDate(),
                tenant.getMaxUsers() != null ? tenant.getMaxUsers() : 0,
                tenant.getMaxProducts() != null ? tenant.getMaxProducts() : 0,
                tenant.getMaxCustomers() != null ? tenant.getMaxCustomers() : 0,
                tenant.getMaxInvoicesPerMonth() != null ? tenant.getMaxInvoicesPerMonth() : 0,
                tenant.isAdvancedReporting(),
                tenant.isApiAccess(),
                tenant.isPrioritySupport()
        );
    }

    private void applyPlanLimits(Tenant tenant, SubscriptionPlan plan) {
        SubscriptionLimits limits = PLAN_LIMITS.get(plan);
        if (limits != null) {
            tenant.setMaxUsers(limits.maxUsers);
            tenant.setMaxProducts(limits.maxProducts);
            tenant.setMaxCustomers(limits.maxCustomers);
            tenant.setMaxInvoicesPerMonth(limits.maxInvoicesPerMonth);
            tenant.setAdvancedReporting(limits.advancedReporting);
            tenant.setApiAccess(limits.apiAccess);
            tenant.setPrioritySupport(limits.prioritySupport);
        }
    }

    // Classe interne pour les limites
    private static class SubscriptionLimits {
        final int maxUsers;
        final int maxProducts;
        final int maxCustomers;
        final int maxInvoicesPerMonth;
        final boolean advancedReporting;
        final boolean apiAccess;
        final boolean prioritySupport;

        SubscriptionLimits(int maxUsers, int maxProducts, int maxCustomers, int maxInvoicesPerMonth,
                          boolean advancedReporting, boolean apiAccess, boolean prioritySupport) {
            this.maxUsers = maxUsers;
            this.maxProducts = maxProducts;
            this.maxCustomers = maxCustomers;
            this.maxInvoicesPerMonth = maxInvoicesPerMonth;
            this.advancedReporting = advancedReporting;
            this.apiAccess = apiAccess;
            this.prioritySupport = prioritySupport;
        }
    }

    // Classe pour retourner le statut d'abonnement
    public static class SubscriptionStatus {
        public final SubscriptionPlan plan;
        public final boolean active;
        public final LocalDateTime trialEndDate;
        public final LocalDateTime subscriptionEndDate;
        public final int maxUsers;
        public final int maxProducts;
        public final int maxCustomers;
        public final int maxInvoicesPerMonth;
        public final boolean advancedReporting;
        public final boolean apiAccess;
        public final boolean prioritySupport;

        public SubscriptionStatus(SubscriptionPlan plan, boolean active, LocalDateTime trialEndDate,
                                LocalDateTime subscriptionEndDate, int maxUsers, int maxProducts,
                                int maxCustomers, int maxInvoicesPerMonth, boolean advancedReporting,
                                boolean apiAccess, boolean prioritySupport) {
            this.plan = plan;
            this.active = active;
            this.trialEndDate = trialEndDate;
            this.subscriptionEndDate = subscriptionEndDate;
            this.maxUsers = maxUsers;
            this.maxProducts = maxProducts;
            this.maxCustomers = maxCustomers;
            this.maxInvoicesPerMonth = maxInvoicesPerMonth;
            this.advancedReporting = advancedReporting;
            this.apiAccess = apiAccess;
            this.prioritySupport = prioritySupport;
        }
    }
}