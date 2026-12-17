package com.shravani.ticketbooking.dto;

import com.shravani.ticketbooking.model.SeatType;

public record SeatResponse(Long id, String rowLabel, int seatNumber, SeatType seatType) {
}