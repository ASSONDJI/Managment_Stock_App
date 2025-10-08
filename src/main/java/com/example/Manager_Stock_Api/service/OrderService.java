package com.example.Manager_Stock_Api.service;

import com.example.Manager_Stock_Api.entity.*;
import com.example.Manager_Stock_Api.enums.NotificationType;
import com.example.Manager_Stock_Api.enums.OrderStatus;
import com.example.Manager_Stock_Api.enums.UserRole;
import com.example.Manager_Stock_Api.repository.OrderRepository;
import com.example.Manager_Stock_Api.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private SubscriptionService subscriptionService;

    public Order createOrder(Order order, User requestedBy) {
        // Validate subscription limits
        Tenant tenant = requestedBy.getTenant();
        List<Order> existingOrders = orderRepository.findByTenantId(tenant.getId());
        if (!subscriptionService.checkLimit(tenant.getId(), "orders", existingOrders.size() + 1)) {
            throw new RuntimeException("Limite d'ordres atteinte pour votre abonnement");
        }

        // Calculate total amount
        BigDecimal total = calculateOrderTotal(order);
        order.setTotalAmount(total);

        // Set initial status
        order.setStatus(OrderStatus.DRAFT);
        order.setRequestedBy(requestedBy);
        order.setTenant(tenant);

        Order savedOrder = orderRepository.save(order);

        // Generate order number
        savedOrder.setOrderNumber(generateOrderNumber(savedOrder.getId()));
        return orderRepository.save(savedOrder);
    }

    public Order submitForApproval(Long orderId, User user) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Commande non trouvée"));

        // Check permissions
        if (!order.getTenant().getId().equals(user.getTenant().getId())) {
            throw new RuntimeException("Accès non autorisé");
        }

        if (order.getRequestedBy().getId().equals(user.getId())) {
            throw new RuntimeException("Vous ne pouvez pas approuver votre propre commande");
        }

        order.submitForApproval();
        Order savedOrder = orderRepository.save(order);

        // Notify approvers
        notifyApprovers(savedOrder);

        return savedOrder;
    }

    public Order approveOrder(Long orderId, User approver, String notes) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Commande non trouvée"));

        // Check permissions
        if (!order.canBeApprovedBy(approver)) {
            throw new RuntimeException("Vous n'avez pas les droits pour approuver cette commande");
        }

        if (!order.getTenant().getId().equals(approver.getTenant().getId())) {
            throw new RuntimeException("Accès non autorisé");
        }

        order.approve(approver, notes);
        Order savedOrder = orderRepository.save(order);

        // Notify requester
        notifyOrderApproved(savedOrder);

        return savedOrder;
    }

    public Order rejectOrder(Long orderId, User rejector, String reason) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Commande non trouvée"));

        // Check permissions
        if (!order.canBeApprovedBy(rejector)) {
            throw new RuntimeException("Vous n'avez pas les droits pour rejeter cette commande");
        }

        if (!order.getTenant().getId().equals(rejector.getTenant().getId())) {
            throw new RuntimeException("Accès non autorisé");
        }

        order.reject(rejector, reason);
        Order savedOrder = orderRepository.save(order);

        // Notify requester
        notifyOrderRejected(savedOrder);

        return savedOrder;
    }

    public List<Order> getOrdersForTenant(Long tenantId) {
        return orderRepository.findByTenantIdOrderByCreatedAtDesc(tenantId);
    }

    public List<Order> getPendingOrdersForApproval(Long tenantId, Long userId) {
        return orderRepository.findByTenantIdAndStatusAndRequestedByIdNot(
            tenantId, OrderStatus.PENDING_APPROVAL, userId);
    }

    private BigDecimal calculateOrderTotal(Order order) {
        return order.getItems().stream()
                .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private String generateOrderNumber(Long orderId) {
        return String.format("ORD-%06d", orderId);
    }

    private void notifyApprovers(Order order) {
        // Find all managers/admins in the tenant
        List<User> approvers = getTenantApprovers(order.getTenant().getId());

        for (User approver : approvers) {
            Map<String, Object> templateData = Map.of(
                "orderNumber", order.getOrderNumber(),
                "customerName", order.getCustomer().getName(),
                "totalAmount", order.getTotalAmount().toString(),
                "requestedBy", order.getRequestedBy().getFirstName() + " " + order.getRequestedBy().getLastName(),
                "approvalUrl", "https://app.pmemanager.com/orders/" + order.getId() + "/approve"
            );

            notificationService.createNotificationWithTemplate(
                NotificationType.ORDER_APPROVAL_REQUEST,
                order.getTenant(),
                approver,
                templateData,
                order.getId(),
                "ORDER",
                order.getRequestedBy()
            );
        }
    }

    private void notifyOrderApproved(Order order) {
        Map<String, Object> templateData = Map.of(
            "orderNumber", order.getOrderNumber(),
            "approvedBy", order.getApprovedBy().getFirstName() + " " + order.getApprovedBy().getLastName(),
            "approvalNotes", order.getApprovalNotes() != null ? order.getApprovalNotes() : ""
        );

        notificationService.createNotificationWithTemplate(
            NotificationType.ORDER_APPROVED,
            order.getTenant(),
            order.getRequestedBy(),
            templateData,
            order.getId(),
            "ORDER",
            order.getApprovedBy()
        );
    }

    private void notifyOrderRejected(Order order) {
        Map<String, Object> templateData = Map.of(
            "orderNumber", order.getOrderNumber(),
            "rejectedBy", order.getRejectedBy().getFirstName() + " " + order.getRejectedBy().getLastName(),
            "rejectionReason", order.getRejectionReason()
        );

        notificationService.createNotificationWithTemplate(
            NotificationType.ORDER_REJECTED,
            order.getTenant(),
            order.getRequestedBy(),
            templateData,
            order.getId(),
            "ORDER",
            order.getRejectedBy()
        );
    }

    private List<User> getTenantApprovers(Long tenantId) {
        // This would need a custom repository method to find users with ADMIN/MANAGER roles
        // For now, return empty list - implement when UserRepository is extended
        return List.of();
    }
}