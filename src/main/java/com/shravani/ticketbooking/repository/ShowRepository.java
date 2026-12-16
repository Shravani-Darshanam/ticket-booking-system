package com.shravani.ticketbooking.repository;

import com.shravani.ticketbooking.model.Show;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShowRepository extends JpaRepository<Show, Long> {
}