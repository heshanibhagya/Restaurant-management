package com.sliit.restaurantmanagement.controller;

import com.sliit.restaurantmanagement.dto.InvoiceResponse;
import com.sliit.restaurantmanagement.dto.PaymentRequest;
import com.sliit.restaurantmanagement.entity.Payment;
import com.sliit.restaurantmanagement.service.OrderService;
import com.sliit.restaurantmanagement.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin
public class PaymentController {

    private final PaymentService paymentService;
    private final OrderService orderService;

    public PaymentController(PaymentService paymentService,
                             OrderService orderService) {
        this.paymentService = paymentService;
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InvoiceResponse processPayment(@Valid @RequestBody PaymentRequest request) {
        Payment payment = paymentService.processPayment(request);
        // Return invoice JSON after payment
        return orderService.getInvoice(payment.getOrder().getId());
    }
}

