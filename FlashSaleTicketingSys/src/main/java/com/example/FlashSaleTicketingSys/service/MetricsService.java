package com.example.FlashSaleTicketingSys.service;

import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MetricsService {
    private final MeterRegistry meterRegistry;

    public void incrementOrdersCreated() {
        meterRegistry.counter("flashsale.orders.created").increment();
    }

    public void incrementOptimisticLockRetries() {
        meterRegistry.counter("flashsale.orders.optimisticLockRetries").increment();
    }
}
