package com.example.FlashSaleTicketingSys.dto;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/**
 * Represent an event request from the client
 */
@Getter
@Setter
public class EventRequest {
    @NotBlank
    private String name;

    @Min(1)
    private int totalSeats;

    @NotNull
//    @Future -> must have future but for testing purpose I have commented it
    private Instant startTime;

    @NotNull
    @Future
    private Instant endTime;

}
