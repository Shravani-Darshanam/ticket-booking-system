package com.shravani.ticketbooking.mappers;

import com.shravani.ticketbooking.dto.ShowResponse;
import com.shravani.ticketbooking.dto.ShowSeatResponse;
import com.shravani.ticketbooking.model.Show;
import com.shravani.ticketbooking.model.ShowSeat;

public final class ShowMapper {

    private ShowMapper() {
    }

    public static ShowResponse toShowResponse(Show show) {
        return new ShowResponse(show.getId(),
                EventMapper.toResponse(show.getEvent()),
                VenueMapper.toResponse(show.getVenue()),
                show.getStartTime(),
                show.getPrice());
    }

    public static ShowSeatResponse toShowSeatResponse(ShowSeat showSeat) {
        return new ShowSeatResponse(showSeat.getId(),
                SeatMapper.toResponse(showSeat.getSeat()),
                showSeat.getStatus());
    }
}