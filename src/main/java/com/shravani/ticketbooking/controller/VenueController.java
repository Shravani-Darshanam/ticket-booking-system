package com.shravani.ticketbooking.controller;

import com.shravani.ticketbooking.dto.SeatResponse;
import com.shravani.ticketbooking.dto.VenueRequest;
import com.shravani.ticketbooking.dto.VenueResponse;
import com.shravani.ticketbooking.service.VenueService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/venues")
public class VenueController {

    private final VenueService venueService;

    public VenueController(VenueService venueService) {
        this.venueService = venueService;
    }

    @GetMapping
    public List<VenueResponse> getAllVenues() {
        return venueService.getAllVenues();
    }

    @GetMapping("/{id}")
    public ResponseEntity<VenueResponse> getVenueById(@PathVariable Long id) {
        return venueService.getVenueById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<VenueResponse> createVenue(@RequestBody VenueRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(venueService.createVenue(request));
    }

    @PostMapping("/{id}/seats/generate")
    public ResponseEntity<?> generateSeats(@PathVariable Long id,
                                           @RequestParam int rows,
                                           @RequestParam int seatsPerRow) {
        if (rows < 1 || rows > 26 || seatsPerRow < 1 || seatsPerRow > 50) {
            return ResponseEntity.badRequest()
                    .body("rows must be 1-26 and seatsPerRow must be 1-50");
        }
        if (!venueService.venueExists(id)) {
            return ResponseEntity.notFound().build();
        }
        if (venueService.hasSeats(id)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Seats have already been generated for this venue");
        }
        List<SeatResponse> seats = venueService.generateSeats(id, rows, seatsPerRow);
        return ResponseEntity.status(HttpStatus.CREATED).body(seats);
    }

    @GetMapping("/{id}/seats")
    public ResponseEntity<List<SeatResponse>> getSeats(@PathVariable Long id) {
        if (!venueService.venueExists(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(venueService.getSeats(id));
    }
}