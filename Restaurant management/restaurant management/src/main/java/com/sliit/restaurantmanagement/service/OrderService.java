package com.sliit.restaurantmanagement.service;

import com.sliit.restaurantmanagement.dto.CreateOrderRequest;
import com.sliit.restaurantmanagement.dto.DashboardStatsDto;
import com.sliit.restaurantmanagement.dto.InvoiceItemDto;
import com.sliit.restaurantmanagement.dto.InvoiceResponse;
import com.sliit.restaurantmanagement.dto.OrderItemRequest;
import com.sliit.restaurantmanagement.entity.MenuItem;
import com.sliit.restaurantmanagement.entity.Order;
import com.sliit.restaurantmanagement.entity.OrderItem;
import com.sliit.restaurantmanagement.entity.Payment;
import com.sliit.restaurantmanagement.exception.BadRequestException;
import com.sliit.restaurantmanagement.exception.ResourceNotFoundException;
import com.sliit.restaurantmanagement.repository.MenuItemRepository;
import com.sliit.restaurantmanagement.repository.OrderItemRepository;
import com.sliit.restaurantmanagement.repository.OrderRepository;
import com.sliit.restaurantmanagement.repository.PaymentRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final MenuItemRepository menuItemRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;

    public OrderService(OrderRepository orderRepository,
                        MenuItemRepository menuItemRepository,
                        OrderItemRepository orderItemRepository,
                        PaymentRepository paymentRepository) {
        this.orderRepository = orderRepository;
        this.menuItemRepository = menuItemRepository;
        this.orderItemRepository = orderItemRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public Order createOrder(CreateOrderRequest request) {
        Order order = new Order();
        order.setOrderType(request.getOrderType());
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus("PENDING");
        order = orderRepository.save(order);

        List<OrderItem> orderItems = new ArrayList<>();
        if (request.getItems() != null) {
            for (OrderItemRequest itemReq : request.getItems()) {
                MenuItem menuItem = menuItemRepository.findById(itemReq.getItemId())
                        .orElseThrow(() -> new ResourceNotFoundException("Menu item not found: " + itemReq.getItemId()));

                OrderItem orderItem = new OrderItem();
                orderItem.setOrder(order);
                orderItem.setMenuItem(menuItem);
                orderItem.setQuantity(itemReq.getQuantity());
                orderItem.setSubtotal(menuItem.getPrice()
                        .multiply(BigDecimal.valueOf(itemReq.getQuantity())));
                orderItems.add(orderItem);
            }
            orderItems = orderItemRepository.saveAll(orderItems);
        }
        order.setOrderItems(orderItems);
        return order;
    }

    @Transactional
    public Order addItemsToOrder(Long orderId, List<OrderItemRequest> items) {
        System.out.println("DEBUG Service: Searching for Order ID: " + orderId);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> {
                    System.out.println("DEBUG Service: Order not found: " + orderId);
                    return new ResourceNotFoundException("Order not found: " + orderId);
                });

        System.out.println("DEBUG Service: Found Order ID: " + orderId + " with status: " + order.getStatus());
        if ("PAID".equalsIgnoreCase(order.getStatus())) {
            System.out.println("DEBUG Service: Cannot add items to a PAID order: " + orderId);
            throw new BadRequestException("Cannot add items to a PAID order");
        }

        List<OrderItem> orderItems = order.getOrderItems();
        if (orderItems == null) orderItems = new java.util.ArrayList<>();
        
        for (OrderItemRequest itemReq : items) {
            System.out.println("DEBUG Service: Adding Menu Item ID: " + itemReq.getItemId() + " qty: " + itemReq.getQuantity());
            MenuItem menuItem = menuItemRepository.findById(itemReq.getItemId())
                    .orElseThrow(() -> {
                        System.out.println("DEBUG Service: Menu Item not found: " + itemReq.getItemId());
                        return new ResourceNotFoundException("Menu item not found: " + itemReq.getItemId());
                    });

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setMenuItem(menuItem);
            orderItem.setQuantity(itemReq.getQuantity());
            orderItem.setSubtotal(menuItem.getPrice()
                    .multiply(BigDecimal.valueOf(itemReq.getQuantity())));
            orderItems.add(orderItem);
            System.out.println("DEBUG Service: Attached " + menuItem.getItemName() + " to order list.");
        }
        
        System.out.println("DEBUG Service: Saving " + items.size() + " order items.");
        orderItemRepository.saveAll(orderItems);
        order.setOrderItems(orderItems);
        return order;
    }

    public BigDecimal calculateTotal(Order order) {
        return order.getOrderItems().stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public InvoiceResponse getInvoice(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));

        Payment payment = paymentRepository.findByOrderId(orderId);

        List<InvoiceItemDto> itemDtos = order.getOrderItems().stream().map(oi ->
                InvoiceItemDto.builder()
                        .itemName(oi.getMenuItem().getItemName())
                        .quantity(oi.getQuantity())
                        .unitPrice(oi.getMenuItem().getPrice())
                        .subtotal(oi.getSubtotal())
                        .build()
        ).toList();

        BigDecimal total = calculateTotal(order);

        return InvoiceResponse.builder()
                .orderId(order.getId())
                .orderType(order.getOrderType())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .items(itemDtos)
                .totalAmount(payment != null ? payment.getTotalAmount() : total)
                .cashReceived(payment != null ? payment.getCashReceived() : null)
                .balance(payment != null ? payment.getBalance() : null)
                .paymentDate(payment != null ? payment.getPaymentDate() : null)
                .build();
    }

    // ── Delete Order ──────────────────────────────────────────────────────────

    @Transactional
    public void deleteOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        orderRepository.delete(order);
    }

    // ── Dashboard Statistics ──────────────────────────────────────────────────

    public DashboardStatsDto getDashboardStats() {
        // 1. Order distribution by type
        long dineIn = 0, takeaway = 0, delivery = 0;
        for (Object[] row : orderRepository.countByOrderType()) {
            String type = (String) row[0];
            long count  = ((Number) row[1]).longValue();
            switch (type.toUpperCase()) {
                case "DINE_IN"  -> dineIn    = count;
                case "TAKEAWAY" -> takeaway  = count;
                case "DELIVERY" -> delivery  = count;
            }
        }

        // 2. Weekly order volume — last 7 days, Mon → Sun
        // DAYOFWEEK: 1=Sun, 2=Mon, 3=Tue, 4=Wed, 5=Thu, 6=Fri, 7=Sat
        LocalDateTime since = LocalDateTime.now().minusDays(6).toLocalDate().atStartOfDay();
        long[] dayCounts = new long[8]; // index 0 unused; 1=Sun … 7=Sat
        for (Object[] row : orderRepository.countByDayOfWeekSince(since)) {
            int dayOfWeek = ((Number) row[0]).intValue();
            dayCounts[dayOfWeek] = ((Number) row[1]).longValue();
        }
        // Build Mon(2)…Sun(1) sequence
        int[] monToSun = {2, 3, 4, 5, 6, 7, 1};
        List<Long>   weekly = new ArrayList<>();
        List<String> labels = List.of("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun");
        for (int d : monToSun) weekly.add(dayCounts[d]);

        return DashboardStatsDto.builder()
                .dineInCount(dineIn)
                .takeawayCount(takeaway)
                .deliveryCount(delivery)
                .weeklyOrders(weekly)
                .weeklyLabels(labels)
                .build();
    }

    /** Fetch all paid orders as detailed invoices for printing/history */
    public List<InvoiceResponse> getPaidOrders() {
        return orderRepository.findByStatus("PAID").stream()
                .map(order -> getInvoice(order.getId()))
                .toList();
    }
}



