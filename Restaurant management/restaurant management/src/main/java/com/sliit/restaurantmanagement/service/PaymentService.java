package com.sliit.restaurantmanagement.service;

import com.sliit.restaurantmanagement.dto.PaymentRequest;
import com.sliit.restaurantmanagement.entity.Order;
import com.sliit.restaurantmanagement.entity.Payment;
import com.sliit.restaurantmanagement.exception.BadRequestException;
import com.sliit.restaurantmanagement.exception.ResourceNotFoundException;
import com.sliit.restaurantmanagement.repository.OrderRepository;
import com.sliit.restaurantmanagement.repository.PaymentRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final OrderService orderService;

    public PaymentService(OrderRepository orderRepository,
                          PaymentRepository paymentRepository,
                          OrderService orderService) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.orderService = orderService;
    }

    @Transactional
    public Payment processPayment(PaymentRequest request) {
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + request.getOrderId()));

        if ("PAID".equalsIgnoreCase(order.getStatus())) {
            throw new BadRequestException("Order is already PAID");
        }

        BigDecimal total = orderService.calculateTotal(order);
        BigDecimal cashReceived = request.getCashReceived();

        if (cashReceived.compareTo(total) < 0) {
            throw new BadRequestException("Cash received is less than total amount");
        }

        BigDecimal balance = cashReceived.subtract(total);

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setTotalAmount(total);
        payment.setCashReceived(cashReceived);
        payment.setBalance(balance);
        payment.setPaymentDate(LocalDateTime.now());

        payment = paymentRepository.save(payment);

        order.setStatus("PAID");
        order.setPayment(payment);
        orderRepository.save(order);

        return payment;
    }
}

