package com.example.FlashSaleTicketingSys.service;

import com.example.FlashSaleTicketingSys.entity.Event;
import com.example.FlashSaleTicketingSys.entity.OrderStatus;
import com.example.FlashSaleTicketingSys.entity.TicketOrder;
import com.example.FlashSaleTicketingSys.exception.CustomExceptions;
import com.example.FlashSaleTicketingSys.repository.EventRepository;
import com.example.FlashSaleTicketingSys.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
public class PendingOrderExpiry {
    private final OrderRepository orderRepository;
    private final EventRepository eventRepository;

    @Scheduled(fixedRate = 60_000) // runs every minute
    @Transactional
    public void expirePendingOrders() {
        Instant expiryTime = Instant.now().minusSeconds(5 * 60); // N = 5 min
        List<TicketOrder> pendingOrders = orderRepository.findByStatusAndCreatedAtBefore(
                OrderStatus.PENDING, expiryTime
        );

        for (TicketOrder order : pendingOrders) {
            order.setStatus(OrderStatus.EXPIRED);
            order.setUpdatedAt(Instant.now());
            orderRepository.save(order);

            // Return seats to event
            Event event = eventRepository.findById(order.getEvent().getId())
                    .orElseThrow(() -> new CustomExceptions.EventNotFoundException(order.getEvent().getId()));
            event.setRemainingSeats(event.getRemainingSeats() + order.getQty());
            eventRepository.save(event);
        }
    }
}
