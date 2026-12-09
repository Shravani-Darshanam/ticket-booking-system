package com.shravani.ticketbooking.repository;

import com.shravani.ticketbooking.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, Long> {
}