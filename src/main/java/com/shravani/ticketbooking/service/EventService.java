package com.shravani.ticketbooking.service;

import com.shravani.ticketbooking.dto.EventRequest;
import com.shravani.ticketbooking.dto.EventResponse;
import com.shravani.ticketbooking.mappers.EventMapper;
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

    public List<EventResponse> getAllEvents() {
        return eventRepository.findAll().stream()
                .map(EventMapper::toResponse)
                .toList();
    }

    public Optional<EventResponse> getEventById(Long id) {
        return eventRepository.findById(id).map(EventMapper::toResponse);
    }

    public EventResponse createEvent(EventRequest request) {
        Event saved = eventRepository.save(EventMapper.toEntity(request));
        return EventMapper.toResponse(saved);
    }

    public List<EventResponse> createEvents(List<EventRequest> requests) {
        List<Event> events = requests.stream().map(EventMapper::toEntity).toList();
        return eventRepository.saveAll(events).stream()
                .map(EventMapper::toResponse)
                .toList();
    }

    public Optional<EventResponse> updateEvent(Long id, EventRequest request) {
        return eventRepository.findById(id).map(existing -> {
            EventMapper.updateEntity(existing, request);
            return EventMapper.toResponse(eventRepository.save(existing));
        });
    }

    public boolean deleteEvent(Long id) {
        if (eventRepository.existsById(id)) {
            eventRepository.deleteById(id);
            return true;
        }
        return false;
    }
}