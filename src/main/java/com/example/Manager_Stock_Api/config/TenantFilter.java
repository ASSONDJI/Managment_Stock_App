package com.example.Manager_Stock_Api.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;

import java.io.IOException;

public class TenantFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String tenantHeader = httpRequest.getHeader("X-Tenant-ID");

        if (tenantHeader != null) {
            try {
                Long tenantId = Long.parseLong(tenantHeader);
                TenantContext.setCurrentTenant(tenantId);
            } catch (NumberFormatException e) {
                // Handle invalid tenant ID
            }
        }

        try {
            chain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }
}