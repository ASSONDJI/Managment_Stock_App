package com.example.Manager_Stock_Api.repository;

import com.example.Manager_Stock_Api.entity.EmailTemplate;
import com.example.Manager_Stock_Api.enums.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmailTemplateRepository extends JpaRepository<EmailTemplate, Long> {

    Optional<EmailTemplate> findByTypeAndTenantIdAndActive(NotificationType type, Long tenantId, boolean active);

    Optional<EmailTemplate> findByTypeAndTenantId(NotificationType type, Long tenantId);
}