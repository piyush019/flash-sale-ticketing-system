package com.example.FlashSaleTicketingSys.service;

import com.example.FlashSaleTicketingSys.entity.Event;
import com.example.FlashSaleTicketingSys.entity.OrderStatus;
import com.example.FlashSaleTicketingSys.entity.TicketOrder;
import com.example.FlashSaleTicketingSys.exception.CustomExceptions;
import com.example.FlashSaleTicketingSys.repository.EventRepository;
import com.example.FlashSaleTicketingSys.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class OrderService {
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private final OrderRepository orderRepository;
    private final EventRepository eventRepository;
    private final RetryTemplate retryTemplate;
    private final MetricsService metricsService;

    /**
     * Entry point for creating an order.
     */
    public TicketOrder createOrder(Long eventId, Integer qty, String idempotencyKey) {
        MDC.put("idempotencyKey", idempotencyKey);
        try {
            orderRepository.findByIdempotencyKey(idempotencyKey)
                    .ifPresent(order -> {
                        log.info("Idempotent order exists: {}", order.getId());
                        throw new CustomExceptions.IdempotentOrderExistsException(order);
                    });

            return retryTemplate.execute(retryContext -> {
                metricsService.incrementOptimisticLockRetries();
                return saveOrderWithSeatCheck(eventId, qty, idempotencyKey);
            });
        } finally {
            MDC.remove("idempotencyKey");
        }
    }

    /**
     * Actual seat deduction + order creation.
     * Each retry runs in a new transaction.
     */
    @Transactional
    protected TicketOrder saveOrderWithSeatCheck(Long eventId, int qty, String idempotencyKey) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new CustomExceptions.EventNotFoundException(eventId));

        Instant now = Instant.now();
        if (now.isBefore(event.getStartTime()) || now.isAfter(event.getEndTime())) {
            throw new CustomExceptions.SaleClosedException();
        }

        if (event.getRemainingSeats() < qty) {
            throw new CustomExceptions.OutOfStockException();
        }

        event.setRemainingSeats(event.getRemainingSeats() - qty);
        eventRepository.save(event);

        TicketOrder order = new TicketOrder();
        order.setEvent(event);
        order.setQty(qty);
        order.setStatus(OrderStatus.PENDING);
        order.setIdempotencyKey(idempotencyKey);
        order.setCreatedAt(Instant.now());
        order.setUpdatedAt(Instant.now());

        try {
            TicketOrder saved = orderRepository.save(order);
            metricsService.incrementOrdersCreated();
            log.info("Order created successfully: {}", saved.getId());
            return saved;
        } catch (DataIntegrityViolationException e) {
            return orderRepository.findByIdempotencyKey(idempotencyKey)
                    .orElseThrow(() -> new RuntimeException("Unexpected error saving order"));
        }
    }

    @Transactional(readOnly = true)
    public TicketOrder getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(String.valueOf(id)));
    }

    @Transactional
    public TicketOrder confirmOrder(Long id) {
        TicketOrder order = getOrderById(id);

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException();
        }

        order.setStatus(OrderStatus.CONFIRMED);
        order.setUpdatedAt(Instant.now());
        log.info("Order confirmed: {}", order.getId());
        return orderRepository.save(order);
    }

    @Transactional
    public TicketOrder cancelOrder(Long id) {
        TicketOrder order = getOrderById(id);

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException();
        }

        Event event = eventRepository.findById(order.getEvent().getId())
                .orElseThrow(() -> new CustomExceptions.EventNotFoundException(order.getEvent().getId()));

        event.setRemainingSeats(event.getRemainingSeats() + order.getQty());
        eventRepository.save(event);

        order.setStatus(OrderStatus.CANCELLED);
        order.setUpdatedAt(Instant.now());
        log.info("Order cancelled: {}", order.getId());
        return orderRepository.save(order);
    }
}
