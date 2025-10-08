package com.example.Manager_Stock_Api.dto;

public class AuthResponse {
    private String token;
    private Long tenantId;
    private String subscriptionPlan;

    public AuthResponse() {}

    public AuthResponse(String token, Long tenantId, String subscriptionPlan) {
        this.token = token;
        this.tenantId = tenantId;
        this.subscriptionPlan = subscriptionPlan;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public Long getTenantId() { return tenantId; }
    public void setTenantId(Long tenantId) { this.tenantId = tenantId; }

    public String getSubscriptionPlan() { return subscriptionPlan; }
    public void setSubscriptionPlan(String subscriptionPlan) { this.subscriptionPlan = subscriptionPlan; }
}