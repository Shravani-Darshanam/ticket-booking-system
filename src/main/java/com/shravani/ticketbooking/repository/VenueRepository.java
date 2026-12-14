package com.shravani.ticketbooking.repository;

import com.shravani.ticketbooking.model.Venue;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VenueRepository extends JpaRepository<Venue, Long> {
}