package com.example.FlashSaleTicketingSys;

import com.example.FlashSaleTicketingSys.entity.Event;
import com.example.FlashSaleTicketingSys.entity.OrderStatus;
import com.example.FlashSaleTicketingSys.entity.TicketOrder;
import com.example.FlashSaleTicketingSys.repository.EventRepository;
import com.example.FlashSaleTicketingSys.repository.OrderRepository;
import com.example.FlashSaleTicketingSys.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
class OrderServiceTest {

    @MockBean
    private OrderRepository orderRepository;

    @MockBean
    private EventRepository eventRepository;

    @Autowired
    private OrderService orderService;

    @Test
    void testCreateOrder_successful() {
        Instant now = Instant.now();
        Event event = new Event();
        event.setId(1L);
        event.setName("concert");
        event.setTotalSeats(100);
        event.setRemainingSeats(100);
        event.setStartTime(now.minus(10, TimeUnit.MINUTES.toChronoUnit()));
        event.setEndTime(now.plus(6, TimeUnit.HOURS.toChronoUnit()));

        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(orderRepository.findByIdempotencyKey("abc123")).thenReturn(Optional.empty());

        TicketOrder order = new TicketOrder();
        order.setId(1L);
        order.setEvent(event);
        order.setQty(2);
        order.setStatus(OrderStatus.PENDING);

        when(orderRepository.save(any())).thenReturn(order);

        TicketOrder result = orderService.createOrder(1L, 2, "abc123");

        assertNotNull(result);
        assertEquals(2, result.getQty());
        verify(orderRepository).save(any());
    }
}

