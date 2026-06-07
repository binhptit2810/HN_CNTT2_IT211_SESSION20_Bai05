package com.attraction.controller;

import com.attraction.dto.TicketCategoryDTO;
import com.attraction.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/concert/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @GetMapping("/available")
    public ResponseEntity<Map<Long, List<TicketCategoryDTO>>> getAvailableTickets() {
        Map<Long, List<TicketCategoryDTO>> response = ticketService.getAvailableTicketsGroupedByConcert();
        return ResponseEntity.ok(response);
    }
}
