package com.shravani.ticketbooking.repository;

import com.shravani.ticketbooking.model.Seat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, Long> {

    List<Seat> findByVenueId(Long venueId);

    boolean existsByVenueId(Long venueId);
}