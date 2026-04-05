package com.sliit.restaurantmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;
import lombok.Data;

@Data
public class CreateOrderRequest {

    @NotBlank
    private String orderType; // DINE_IN / TAKEAWAY

    // Items are optional so that an empty order can be created first
    private List<OrderItemRequest> items;
}

