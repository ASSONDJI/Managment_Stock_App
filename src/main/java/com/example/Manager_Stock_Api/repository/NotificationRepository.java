package com.example.Manager_Stock_Api.repository;

import com.example.Manager_Stock_Api.entity.Notification;
import com.example.Manager_Stock_Api.enums.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByStatus(NotificationStatus status);

    List<Notification> findByTenantIdOrderByCreatedAtDesc(Long tenantId);

    List<Notification> findByTenantIdAndCreatedByIdOrderByCreatedAtDesc(Long tenantId, Long userId);

    List<Notification> findByStatusAndNextRetryAtBefore(NotificationStatus status, LocalDateTime now);

    // For cleanup - old notifications
    List<Notification> findByCreatedAtBefore(LocalDateTime cutoffDate);
}