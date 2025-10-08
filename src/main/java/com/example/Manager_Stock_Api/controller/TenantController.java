package com.example.Manager_Stock_Api.controller;

import com.example.Manager_Stock_Api.entity.Tenant;
import com.example.Manager_Stock_Api.enums.SubscriptionPlan;
import com.example.Manager_Stock_Api.service.SubscriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tenants")
public class TenantController {

    @Autowired
    private SubscriptionService subscriptionService;

    @PostMapping("/register")
    public ResponseEntity<Tenant> registerTenant(@RequestParam String companyName) {
        Tenant tenant = subscriptionService.createTenantWithTrial(companyName);
        return ResponseEntity.ok(tenant);
    }

    @PostMapping("/{tenantId}/upgrade")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> upgradeSubscription(
            @PathVariable Long tenantId,
            @RequestParam SubscriptionPlan newPlan) {
        subscriptionService.upgradeSubscription(tenantId, newPlan);
        return ResponseEntity.ok("Subscription upgraded successfully to " + newPlan);
    }

    @GetMapping("/{tenantId}/subscription")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SubscriptionService.SubscriptionStatus> getSubscriptionStatus(@PathVariable Long tenantId) {
        SubscriptionService.SubscriptionStatus status = subscriptionService.getSubscriptionStatus(tenantId);
        return ResponseEntity.ok(status);
    }

    @GetMapping("/{tenantId}/features/{feature}")
    public ResponseEntity<Boolean> checkFeatureAccess(
            @PathVariable Long tenantId,
            @PathVariable String feature) {
        boolean hasAccess = subscriptionService.checkFeatureAccess(tenantId, feature);
        return ResponseEntity.ok(hasAccess);
    }

    @GetMapping("/{tenantId}/limits/{resource}")
    public ResponseEntity<Boolean> checkLimit(
            @PathVariable Long tenantId,
            @PathVariable String resource,
            @RequestParam int currentCount) {
        boolean withinLimit = subscriptionService.checkLimit(tenantId, resource, currentCount);
        return ResponseEntity.ok(withinLimit);
    }
}