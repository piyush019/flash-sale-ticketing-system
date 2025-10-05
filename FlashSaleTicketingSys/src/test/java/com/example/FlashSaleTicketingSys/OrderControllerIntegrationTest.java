package com.example.FlashSaleTicketingSys;

import com.example.FlashSaleTicketingSys.entity.Event;
import com.example.FlashSaleTicketingSys.repository.EventRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EventRepository eventRepository;

    @Test
    void testPlaceOrder_success() throws Exception {
        Event event = new Event();
        event.setName("Concert");
        event.setTotalSeats(10);
        event.setRemainingSeats(10);
        event.setStartTime(Instant.now().minusSeconds(60));
        event.setEndTime(Instant.now().plusSeconds(3600));
        eventRepository.save(event);

        mockMvc.perform(post("/orders")
                        .header("X-Idempotency-Key", "test-key-123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"eventId\": " + event.getId() + ", \"quantity\": 2}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.qty").value(2))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }
}

