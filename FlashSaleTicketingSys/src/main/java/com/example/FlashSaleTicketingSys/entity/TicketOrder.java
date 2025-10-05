package com.example.FlashSaleTicketingSys.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/**
 * Entity class for Order booked.
 *  There is an index on a unique idempotencyKey column which will help in deduplication and faster search
 */

@Entity
@Getter
@Setter
@Table(name = "orders", indexes = {@Index(columnList = "idempotencyKey", unique = true)})
public class TicketOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne()
    @JoinColumn(name = "event_id", referencedColumnName = "id", nullable = false)
    private Event event;
    private int qty;
    @Enumerated(EnumType.STRING)
    private OrderStatus status;
    private String idempotencyKey;
    private Instant createdAt;
    private Instant updatedAt;
    @Version
    private Long version;

    public TicketOrder(){}

    public TicketOrder(Event event, int qty, String idempotencyKey) {
        this.event = event;
        this.qty = qty;
        this.idempotencyKey = idempotencyKey;
        this.status = OrderStatus.PENDING;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }
}
