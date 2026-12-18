
package com.shravani.ticketbooking.service;

import com.shravani.ticketbooking.dto.EventRequest;
import com.shravani.ticketbooking.dto.EventResponse;
import com.shravani.ticketbooking.dto.PageResponse;
import com.shravani.ticketbooking.mappers.EventMapper;
import com.shravani.ticketbooking.model.Event;
import com.shravani.ticketbooking.repository.EventRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EventService {

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    // Get all events
    public List<EventResponse> getAllEvents() {
        return eventRepository.findAll().stream()
                .map(EventMapper::toResponse)
                .toList();
    }

    // Get event by ID
    public EventResponse getEventById(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Event not found: " + id));

        return EventMapper.toResponse(event);
    }

    // Search events with filtering, pagination and sorting
    public PageResponse<EventResponse> searchEvents(
            String city,
            String category,
            String language,
            String q,
            int page,
            int size,
            String sortBy,
            String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Event> events = eventRepository.search(
                city, category, language, q, pageable);

        Page<EventResponse> responsePage =
                events.map(EventMapper::toResponse);

        return PageResponse.from(responsePage);
    }

    // Create event
    public EventResponse createEvent(EventRequest request) {
        Event saved = eventRepository.save(
                EventMapper.toEntity(request));

        return EventMapper.toResponse(saved);
    }

    // Create multiple events
    public List<EventResponse> createEvents(List<EventRequest> requests) {
        List<Event> events = requests.stream()
                .map(EventMapper::toEntity)
                .toList();

        return eventRepository.saveAll(events).stream()
                .map(EventMapper::toResponse)
                .toList();
    }

    // Update event
    public EventResponse updateEvent(Long id, EventRequest request) {
        Event existing = eventRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Event not found: " + id));

        EventMapper.updateEntity(existing, request);

        Event updated = eventRepository.save(existing);

        return EventMapper.toResponse(updated);
    }

    // Delete event
    public void deleteEvent(Long id) {
        if (!eventRepository.existsById(id)) {
            throw new RuntimeException("Event not found: " + id);
        }

        eventRepository.deleteById(id);
    }
}
