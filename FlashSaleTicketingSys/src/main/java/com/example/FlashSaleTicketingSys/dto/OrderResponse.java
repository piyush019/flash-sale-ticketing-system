package com.example.FlashSaleTicketingSys.dto;

import com.example.FlashSaleTicketingSys.entity.OrderStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/**
 * Represent Response object for Order booking
 */
@Getter
@Setter
public class OrderResponse {
    private Long id;
    private Long eventId;
    private Integer qty;
    private OrderStatus status;
    private Instant createdAt;
    private Instant updatedAt;
}
