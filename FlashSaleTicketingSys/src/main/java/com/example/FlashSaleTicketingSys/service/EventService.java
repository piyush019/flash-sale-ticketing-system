package com.example.FlashSaleTicketingSys.service;

import com.example.FlashSaleTicketingSys.entity.Event;
import com.example.FlashSaleTicketingSys.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EventService {
    private final EventRepository eventRepository;

    @Transactional
    public Event createEvent(Event event) {
        return eventRepository.save(event);
    }

    public Optional<Event> getEvent(Long id) {
        return eventRepository.findById(id);
    }
}
