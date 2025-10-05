package com.example.FlashSaleTicketingSys.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/**
 * Entity class for Event
 */

@Entity
@Getter
@Setter
@Table(name = "events")
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private int totalSeats;
    private int remainingSeats;
    private Instant startTime;
    private Instant endTime;
    @Version
    private Long version;

    public Event(){

    }

    public Event(String name, int totalSeats, Instant startTime, Instant endTime) {
        this.name = name;
        this.totalSeats = totalSeats;
        this.remainingSeats = totalSeats;
        this.startTime = startTime;
        this.endTime = endTime;
    }
}
