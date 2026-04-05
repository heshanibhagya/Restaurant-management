package com.sliit.restaurantmanagement.controller;

import com.sliit.restaurantmanagement.repository.MenuItemRepository;
import com.sliit.restaurantmanagement.repository.OrderItemRepository;
import com.sliit.restaurantmanagement.repository.OrderRepository;
import com.sliit.restaurantmanagement.repository.PaymentRepository;
import java.util.Map;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/debug")
@CrossOrigin
public class DebugController {

    private final MenuItemRepository menuItemRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;

    public DebugController(MenuItemRepository menuItemRepository,
                           OrderRepository orderRepository,
                           OrderItemRepository orderItemRepository,
                           PaymentRepository paymentRepository) {
        this.menuItemRepository = menuItemRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.paymentRepository = paymentRepository;
    }

    @GetMapping("/counts")
    public Map<String, Long> counts() {
        return Map.of(
                "menu_items", menuItemRepository.count(),
                "orders", orderRepository.count(),
                "order_items", orderItemRepository.count(),
                "payments", paymentRepository.count()
        );
    }
}

