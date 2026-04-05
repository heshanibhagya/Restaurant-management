package com.sliit.restaurantmanagement.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class InvoiceResponse {

    private Long orderId;
    private String orderType;
    private String status;
    private LocalDateTime createdAt;

    private List<InvoiceItemDto> items;

    private BigDecimal totalAmount;
    private BigDecimal cashReceived;
    private BigDecimal balance;
    private LocalDateTime paymentDate;
}

