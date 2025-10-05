package com.example.FlashSaleTicketingSys.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * Represent an order request from the client
 */
@Getter
@Setter
public class OrderRequest {
    @NotNull
    private Long eventId;

    @Min(1)
    private Integer quantity;
}
