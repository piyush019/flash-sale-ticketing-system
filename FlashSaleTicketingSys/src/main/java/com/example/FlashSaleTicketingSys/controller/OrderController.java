package com.example.FlashSaleTicketingSys.controller;

import com.example.FlashSaleTicketingSys.dto.OrderRequest;
import com.example.FlashSaleTicketingSys.dto.OrderResponse;
import com.example.FlashSaleTicketingSys.entity.TicketOrder;
import com.example.FlashSaleTicketingSys.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

/**
 * Controller class for Order related queries.
 */

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(@RequestHeader(value = "X-Idempotency-Key", required = false) String idempotencyKey,
                                        @RequestBody OrderRequest request) {
        TicketOrder ticketOrder = orderService.createOrder(request.getEventId(), request.getQuantity(), idempotencyKey);
        OrderResponse response = toResponse(ticketOrder);

        return ResponseEntity
                .created(URI.create("/orders/" + ticketOrder.getId()))
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id) {
        TicketOrder order = orderService.getOrderById(id);
        return ResponseEntity.ok(toResponse(order));
    }


    @PostMapping("/{id}/confirm")
    public ResponseEntity<OrderResponse> confirmOrder(@PathVariable Long id) {
        TicketOrder order = orderService.confirmOrder(id);
        return ResponseEntity.ok(toResponse(order));
    }


    @PostMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable Long id) {
        TicketOrder order = orderService.cancelOrder(id);
        return ResponseEntity.ok(toResponse(order));
    }

    private OrderResponse toResponse(TicketOrder order) {
        OrderResponse dto = new OrderResponse();
        dto.setId(order.getId());
        dto.setEventId(order.getEvent().getId());
        dto.setQty(order.getQty());
        dto.setStatus(order.getStatus());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setUpdatedAt(order.getUpdatedAt());
        return dto;
    }
}
