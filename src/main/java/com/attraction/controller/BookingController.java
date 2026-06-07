package com.attraction.controller;

import com.attraction.dto.CheckoutRequest;
import com.attraction.dto.CheckoutResponse;
import com.attraction.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/concert/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/checkout")
    public ResponseEntity<CheckoutResponse> checkout(@RequestBody CheckoutRequest request) {
        CheckoutResponse response = bookingService.checkout(request);
        return ResponseEntity.ok(response);
    }
}
