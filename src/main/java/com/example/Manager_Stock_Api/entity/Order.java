package com.example.Manager_Stock_Api.entity;

import com.example.Manager_Stock_Api.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String orderNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Enumerated(EnumType.STRING)
    private OrderStatus status = OrderStatus.DRAFT;

    private BigDecimal totalAmount;
    private String notes;

    // Workflow fields
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requested_by")
    private User requestedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approvedBy;

    private String approvalNotes;
    private LocalDateTime approvedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rejected_by")
    private User rejectedBy;

    private String rejectionReason;
    private LocalDateTime rejectedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id")
    private Tenant tenant;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderItem> items;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // Helper methods for workflow
    public boolean isPendingApproval() {
        return status == OrderStatus.PENDING_APPROVAL;
    }

    public boolean canBeApprovedBy(User user) {
        return user.getRole().name().equals("ADMIN") || user.getRole().name().equals("MANAGER");
    }

    public void approve(User approver, String notes) {
        this.status = OrderStatus.APPROVED;
        this.approvedBy = approver;
        this.approvalNotes = notes;
        this.approvedAt = LocalDateTime.now();
    }

    public void reject(User rejector, String reason) {
        this.status = OrderStatus.REJECTED;
        this.rejectedBy = rejector;
        this.rejectionReason = reason;
        this.rejectedAt = LocalDateTime.now();
    }

    public void submitForApproval() {
        this.status = OrderStatus.PENDING_APPROVAL;
    }
}