package com.example.FlashSaleTicketingSys.controller;

import com.example.FlashSaleTicketingSys.dto.EventRequest;
import com.example.FlashSaleTicketingSys.entity.Event;
import com.example.FlashSaleTicketingSys.service.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller class for Event.<br>
 * {@link PostMapping} Method {@link #createEvent(EventRequest)} saves the event in the DB and returns it as well . <br>
 * {@link GetMapping} Method {@link #get(Long)} takes an event Id and returns the event or {@link ResponseEntity#notFound()} <br>
 */
@RestController
@RequestMapping("/events")
@RequiredArgsConstructor
public class EventController {
    private final EventService eventService;

    @PostMapping
    public ResponseEntity<Event> createEvent(@Valid @RequestBody EventRequest eventRequest){
        Event event = new Event();
        event.setName(eventRequest.getName());
        event.setTotalSeats(eventRequest.getTotalSeats());
        event.setRemainingSeats(eventRequest.getTotalSeats());
        event.setStartTime(eventRequest.getStartTime());
        event.setEndTime(eventRequest.getEndTime());

        Event serviceEvent = eventService.createEvent(event);
        return ResponseEntity.ok(serviceEvent);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        return eventService.getEvent(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
