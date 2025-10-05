package com.example.FlashSaleTicketingSys.exception;

import jakarta.persistence.OptimisticLockException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionalHandler {
    @ExceptionHandler(CustomExceptions.OutOfStockException.class)
    public ResponseEntity<?> handleOutOfStock(CustomExceptions.OutOfStockException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body("out of stock");
    }


    @ExceptionHandler(CustomExceptions.SaleClosedException.class)
    public ResponseEntity<?> handleSaleClosed(CustomExceptions.SaleClosedException exception) {
        return ResponseEntity.status(422).body("sale closed");
    }


    @ExceptionHandler(CustomExceptions.IdempotentOrderExistsException.class)
    public ResponseEntity<?> handleIdempotent(CustomExceptions.IdempotentOrderExistsException exception) {
        return ResponseEntity.ok(exception.getTicketOrder());
    }

    @ExceptionHandler(CustomExceptions.EventNotFoundException.class)
    public ResponseEntity<?> handleEventNotFound(CustomExceptions.EventNotFoundException exception) {
        return ResponseEntity.ok(exception.getEventId());
    }


    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> handleBadRequest(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(exception.getMessage());
    }


    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<?> handleIllegalState(IllegalStateException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
    }


    @ExceptionHandler(OptimisticLockException.class)
    public ResponseEntity<?> handleOptimistic(OptimisticLockException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body("conflict, please retry");
    }


    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGeneric(Exception exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(exception.getMessage());
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<String> handleMissingHeader(MissingRequestHeaderException ex) {
        return ResponseEntity.badRequest().body("X-Idempotency-Key header is required");
    }
}
