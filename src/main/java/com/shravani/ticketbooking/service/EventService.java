package com.shravani.ticketbooking.service;

import com.shravani.ticketbooking.model.Event;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class EventService {
    private final List<Event> events = new ArrayList<>();

    public EventService(){
        events.add(new Event(1L, "Leo", "MOVIE", "Hyderabad", "Telugu"));
        events.add(new Event(2L, "Coldplay Live", "CONCERT", "Mumbai", "English"));

    }
    public List<Event> getAllEvents() {
        return events;
    }


}
