package com.shravani.ticketbooking.controller;

import com.shravani.ticketbooking.dto.CreateShowRequest;
import com.shravani.ticketbooking.dto.ShowResponse;
import com.shravani.ticketbooking.dto.ShowSeatResponse;
import com.shravani.ticketbooking.service.ShowService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/shows")
public class ShowController {

    private final ShowService showService;

    public ShowController(ShowService showService) {
        this.showService = showService;
    }

    @GetMapping
    public List<ShowResponse> getAllShows() {
        return showService.getAllShows();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ShowResponse> getShowById(@PathVariable Long id) {
        return showService.getShowById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createShow(@RequestBody CreateShowRequest request) {
        if (request.eventId() == null || request.venueId() == null
                || request.startTime() == null || request.price() == null) {
            return ResponseEntity.badRequest()
                    .body("eventId, venueId, startTime and price are required");
        }
        if (request.price().signum() <= 0) {
            return ResponseEntity.badRequest().body("price must be greater than 0");
        }
        if (!showService.eventExists(request.eventId())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Event not found");
        }
        if (!showService.venueExists(request.venueId())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Venue not found");
        }
        if (!showService.venueHasSeats(request.venueId())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Venue has no seats. Generate seats first.");
        }
        ShowResponse created = showService.createShow(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}/seats")
    public ResponseEntity<List<ShowSeatResponse>> getShowSeats(@PathVariable Long id) {
        if (!showService.showExists(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(showService.getShowSeats(id));
    }
}