package com.shravani.ticketbooking.repository;

import com.shravani.ticketbooking.model.Show;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShowRepository extends JpaRepository<Show, Long> {

    List<Show> findByEventIdOrderByStartTimeAsc(Long eventId);
}