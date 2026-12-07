package com.shravani.ticketbooking.service;

import com.shravani.ticketbooking.model.Event;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class EventService {

    private final List<Event> events = new ArrayList<>();
    private long nextId = 3;

    public EventService() {
        events.add(new Event(1L, "Leo", "MOVIE", "Hyderabad", "Telugu"));
        events.add(new Event(2L, "Coldplay Live", "CONCERT", "Mumbai", "English"));
    }

    public List<Event> getAllEvents() {
        return events;
    }

    public Optional<Event> getEventById(Long id) {
        return events.stream()
                .filter(e -> e.id().equals(id))
                .findFirst();
    }

    public Event createEvent(Event event) {
        Event created = new Event(nextId++, event.title(), event.category(),
                event.city(), event.language());
        events.add(created);
        return created;
    }

    public Optional<Event> updateEvent(Long id, Event updated) {
        for (int i = 0; i < events.size(); i++) {
            if (events.get(i).id().equals(id)) {
                Event replaced = new Event(id, updated.title(), updated.category(),
                        updated.city(), updated.language());
                events.set(i, replaced);
                return Optional.of(replaced);
            }
        }
        return Optional.empty();
    }

    public boolean deleteEvent(Long id) {
        return events.removeIf(e -> e.id().equals(id));
    }
}