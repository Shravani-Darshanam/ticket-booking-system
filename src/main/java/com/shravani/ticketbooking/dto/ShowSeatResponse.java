package com.shravani.ticketbooking.dto;

import com.shravani.ticketbooking.model.ShowSeatStatus;

public record ShowSeatResponse(Long id, SeatResponse seat, ShowSeatStatus status) {
}