package com.example.FlashSaleTicketingSys.repository;

import com.example.FlashSaleTicketingSys.entity.OrderStatus;
import com.example.FlashSaleTicketingSys.entity.TicketOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<TicketOrder, Long> {
    Optional<TicketOrder> findByIdempotencyKey(String idempotencyKey);

    List<TicketOrder> findByStatusAndCreatedAtBefore(OrderStatus status, Instant time);
}
