package com.shravani.ticketbooking.service;

import com.shravani.ticketbooking.dto.SeatResponse;
import com.shravani.ticketbooking.dto.VenueRequest;
import com.shravani.ticketbooking.dto.VenueResponse;
import com.shravani.ticketbooking.mappers.SeatMapper;
import com.shravani.ticketbooking.mappers.VenueMapper;
import com.shravani.ticketbooking.model.Seat;
import com.shravani.ticketbooking.model.SeatType;
import com.shravani.ticketbooking.model.Venue;
import com.shravani.ticketbooking.repository.SeatRepository;
import com.shravani.ticketbooking.repository.VenueRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class VenueService {

    private final VenueRepository venueRepository;
    private final SeatRepository seatRepository;

    public VenueService(VenueRepository venueRepository, SeatRepository seatRepository) {
        this.venueRepository = venueRepository;
        this.seatRepository = seatRepository;
    }

    public List<VenueResponse> getAllVenues() {
        return venueRepository.findAll().stream()
                .map(VenueMapper::toResponse)
                .toList();
    }

    public Optional<VenueResponse> getVenueById(Long id) {
        return venueRepository.findById(id).map(VenueMapper::toResponse);
    }

    public VenueResponse createVenue(VenueRequest request) {
        Venue saved = venueRepository.save(VenueMapper.toEntity(request));
        return VenueMapper.toResponse(saved);
    }

    public boolean venueExists(Long id) {
        return venueRepository.existsById(id);
    }

    public boolean hasSeats(Long venueId) {
        return seatRepository.existsByVenueId(venueId);
    }

    public List<SeatResponse> getSeats(Long venueId) {
        return seatRepository.findByVenueId(venueId).stream()
                .map(SeatMapper::toResponse)
                .toList();
    }

    @Transactional
    public List<SeatResponse> generateSeats(Long venueId, int rows, int seatsPerRow) {
        Venue venue = venueRepository.findById(venueId).orElseThrow();

        List<Seat> seats = new ArrayList<>();
        for (int r = 0; r < rows; r++) {
            String rowLabel = String.valueOf((char) ('A' + r));
            for (int n = 1; n <= seatsPerRow; n++) {
                Seat seat = new Seat();
                seat.setVenue(venue);
                seat.setRowLabel(rowLabel);
                seat.setSeatNumber(n);
                seat.setSeatType(SeatType.REGULAR);
                seats.add(seat);
            }
        }
        return seatRepository.saveAll(seats).stream()
                .map(SeatMapper::toResponse)
                .toList();
    }
}