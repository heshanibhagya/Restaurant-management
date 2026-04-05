package com.sliit.restaurantmanagement.controller;

import com.sliit.restaurantmanagement.dto.CreateOrderRequest;
import com.sliit.restaurantmanagement.dto.DashboardStatsDto;
import com.sliit.restaurantmanagement.dto.InvoiceResponse;
import com.sliit.restaurantmanagement.dto.OrderItemRequest;
import com.sliit.restaurantmanagement.entity.Order;
import com.sliit.restaurantmanagement.service.OrderService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order createOrder(@Valid @RequestBody CreateOrderRequest request) {
        return orderService.createOrder(request);
    }

    @PostMapping("/{orderId}/items")
    public Order addItems(@PathVariable Long orderId,
            @Valid @RequestBody List<OrderItemRequest> items) {
        System.out.println("DEBUG: Received request to add items to Order ID: " + orderId);
        System.out.println("DEBUG: Items to add: " + items);
        try {
            Order updatedOrder = orderService.addItemsToOrder(orderId, items);
            System.out.println("DEBUG: Successfully added items to Order ID: " + orderId);
            return updatedOrder;
        } catch (Exception e) {
            System.out.println("DEBUG: Error adding items to Order ID: " + orderId + " - " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @GetMapping("/{orderId}/invoice")
    public InvoiceResponse getInvoice(@PathVariable Long orderId) {
        return orderService.getInvoice(orderId);
    }

    /** Get all historical paid orders (for printing) */
    @GetMapping("/paid")
    public List<InvoiceResponse> getPaidOrders() {
        return orderService.getPaidOrders();
    }

    /** Dashboard statistics — order distribution + weekly volume */
    @GetMapping("/stats")
    public DashboardStatsDto getDashboardStats() {
        return orderService.getDashboardStats();
    }

    /** Delete an order and all its associated items */
    @DeleteMapping("/delete-order/{orderId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOrder(@PathVariable Long orderId) {
        orderService.deleteOrder(orderId);
    }
}
