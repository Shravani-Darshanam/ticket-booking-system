package com.shravani.ticketbooking.mappers;

import com.shravani.ticketbooking.dto.EventRequest;
import com.shravani.ticketbooking.dto.EventResponse;
import com.shravani.ticketbooking.model.Event;

public final class EventMapper {

    private EventMapper() {
    }

    public static EventResponse toResponse(Event event) {
        return new EventResponse(event.getId(), event.getTitle(), event.getCategory(),
                event.getCity(), event.getLanguage());
    }

    public static Event toEntity(EventRequest request) {
        Event event = new Event();
        updateEntity(event, request);
        return event;
    }

    public static void updateEntity(Event event, EventRequest request) {
        event.setTitle(request.title());
        event.setCategory(request.category());
        event.setCity(request.city());
        event.setLanguage(request.language());
    }
}