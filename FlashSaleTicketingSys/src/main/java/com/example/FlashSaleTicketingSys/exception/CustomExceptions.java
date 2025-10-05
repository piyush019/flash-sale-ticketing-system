package com.example.FlashSaleTicketingSys.exception;

import com.example.FlashSaleTicketingSys.entity.TicketOrder;
import lombok.Getter;

public class CustomExceptions {
    public static class OutOfStockException extends RuntimeException {}
    public static class SaleClosedException extends RuntimeException {}
    @Getter
    public static class EventNotFoundException extends RuntimeException{
        private final Long eventId;
        public EventNotFoundException(Long eventId) {
            this.eventId = eventId;
        }
    }
    @Getter
    public static class IdempotentOrderExistsException extends RuntimeException {
        private final TicketOrder ticketOrder;
        public IdempotentOrderExistsException(TicketOrder ticketOrder) {
            this.ticketOrder = ticketOrder;
        }
    }
}
