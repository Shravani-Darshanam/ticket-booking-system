package com.shravani.ticketbooking.mappers;

import com.shravani.ticketbooking.dto.VenueRequest;
import com.shravani.ticketbooking.dto.VenueResponse;
import com.shravani.ticketbooking.model.Venue;

public final class VenueMapper {

    private VenueMapper() {
    }

    public static VenueResponse toResponse(Venue venue) {
        return new VenueResponse(venue.getId(), venue.getName(), venue.getCity(), venue.getAddress());
    }

    public static Venue toEntity(VenueRequest request) {
        Venue venue = new Venue();
        venue.setName(request.name());
        venue.setCity(request.city());
        venue.setAddress(request.address());
        return venue;
    }
}