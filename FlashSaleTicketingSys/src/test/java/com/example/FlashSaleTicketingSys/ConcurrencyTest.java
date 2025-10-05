package com.example.FlashSaleTicketingSys;

import com.example.FlashSaleTicketingSys.entity.Event;
import com.example.FlashSaleTicketingSys.repository.EventRepository;
import com.example.FlashSaleTicketingSys.repository.OrderRepository;
import com.example.FlashSaleTicketingSys.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class ConcurrencyTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void testNoOversellUnderConcurrency() throws InterruptedException {
        Event event = new Event();
        event.setName("Flash Sale Event");
        event.setTotalSeats(50);
        event.setRemainingSeats(50);
        event.setStartTime(Instant.now().minusSeconds(60));
        event.setEndTime(Instant.now().plusSeconds(3600));
        eventRepository.save(event);

        int threadCount = 500;
        ExecutorService executor = Executors.newFixedThreadPool(50);
        CountDownLatch latch = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            int finalI = i;
            executor.submit(() -> {
                try {
                    orderService.createOrder(event.getId(), 1, "key-" + finalI);
                } catch (Exception ignored) {
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        // verify no oversell
        Event updatedEvent = eventRepository.findById(event.getId()).orElseThrow();
        int orders = orderRepository.findAll().size();

        assertEquals(0, updatedEvent.getRemainingSeats());
        assertEquals(50, orders);
    }
}

