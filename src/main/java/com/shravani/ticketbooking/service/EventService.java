package com.shravani.ticketbooking.service;

import com.shravani.ticketbooking.model.Event;
import com.shravani.ticketbooking.repository.EventRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EventService {

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    public Optional<Event> getEventById(Long id) {
        return eventRepository.findById(id);
    }

    public Event createEvent(Event event) {
        event.setId(null);
        return eventRepository.save(event);
    }

    public Optional<Event> updateEvent(Long id, Event updated) {
        return eventRepository.findById(id).map(existing -> {
            existing.setTitle(updated.getTitle());
            existing.setCategory(updated.getCategory());
            existing.setCity(updated.getCity());
            existing.setLanguage(updated.getLanguage());
            return eventRepository.save(existing);
        });
    }

    public boolean deleteEvent(Long id) {
        if (eventRepository.existsById(id)) {
            eventRepository.deleteById(id);
            return true;
        }
        return false;
    }
    public List<Event> createEvents(List<Event> events) {
        events.forEach(e -> e.setId(null));
        return eventRepository.saveAll(events);
    }
}