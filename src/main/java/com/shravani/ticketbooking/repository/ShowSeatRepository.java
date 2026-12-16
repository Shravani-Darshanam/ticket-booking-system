package com.shravani.ticketbooking.repository;

import com.shravani.ticketbooking.model.ShowSeat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShowSeatRepository extends JpaRepository<ShowSeat, Long> {

    List<ShowSeat> findByShowIdOrderBySeatRowLabelAscSeatSeatNumberAsc(Long showId);
}