package com.shravani.ticketbooking.mappers;

import com.shravani.ticketbooking.dto.SeatResponse;
import com.shravani.ticketbooking.model.Seat;

public final class SeatMapper {

    private SeatMapper() {
    }

    public static SeatResponse toResponse(Seat seat) {
        return new SeatResponse(seat.getId(), seat.getRowLabel(), seat.getSeatNumber(), seat.getSeatType());
    }
}