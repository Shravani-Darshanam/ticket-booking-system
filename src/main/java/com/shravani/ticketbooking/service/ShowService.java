package com.shravani.ticketbooking.service;

import com.shravani.ticketbooking.dto.CreateShowRequest;
import com.shravani.ticketbooking.dto.ShowResponse;
import com.shravani.ticketbooking.dto.ShowSeatResponse;
import com.shravani.ticketbooking.exception.ConflictException;
import com.shravani.ticketbooking.exception.ResourceNotFoundException;
import com.shravani.ticketbooking.mappers.ShowMapper;
import com.shravani.ticketbooking.model.Event;
import com.shravani.ticketbooking.model.Seat;
import com.shravani.ticketbooking.model.Show;
import com.shravani.ticketbooking.model.ShowSeat;
import com.shravani.ticketbooking.model.ShowSeatStatus;
import com.shravani.ticketbooking.model.Venue;
import com.shravani.ticketbooking.repository.EventRepository;
import com.shravani.ticketbooking.repository.SeatRepository;
import com.shravani.ticketbooking.repository.ShowRepository;
import com.shravani.ticketbooking.repository.ShowSeatRepository;
import com.shravani.ticketbooking.repository.VenueRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ShowService {

    private static final Logger log = LoggerFactory.getLogger(ShowService.class);

    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final EventRepository eventRepository;
    private final VenueRepository venueRepository;
    private final SeatRepository seatRepository;

    public ShowService(ShowRepository showRepository,
                       ShowSeatRepository showSeatRepository,
                       EventRepository eventRepository,
                       VenueRepository venueRepository,
                       SeatRepository seatRepository) {
        this.showRepository = showRepository;
        this.showSeatRepository = showSeatRepository;
        this.eventRepository = eventRepository;
        this.venueRepository = venueRepository;
        this.seatRepository = seatRepository;
    }

    public List<ShowResponse> getAllShows() {
        return showRepository.findAll().stream()
                .map(ShowMapper::toShowResponse)
                .toList();
    }

    public ShowResponse getShowById(Long id) {
        Show show = showRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Show not found with id " + id));
        return ShowMapper.toShowResponse(show);
    }

    public List<ShowResponse> getShowsByEvent(Long eventId) {
        if (!eventRepository.existsById(eventId)) {
            throw new ResourceNotFoundException("Event not found with id " + eventId);
        }
        return showRepository.findByEventIdOrderByStartTimeAsc(eventId).stream()
                .map(ShowMapper::toShowResponse)
                .toList();
    }

    public List<ShowSeatResponse> getShowSeats(Long showId) {
        if (!showRepository.existsById(showId)) {
            throw new ResourceNotFoundException("Show not found with id " + showId);
        }
        return showSeatRepository.findByShowIdOrderBySeatRowLabelAscSeatSeatNumberAsc(showId).stream()
                .map(ShowMapper::toShowSeatResponse)
                .toList();
    }

    @Transactional
    public ShowResponse createShow(CreateShowRequest request) {
        Event event = eventRepository.findById(request.eventId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Event not found with id " + request.eventId()));
        Venue venue = venueRepository.findById(request.venueId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Venue not found with id " + request.venueId()));

        List<Seat> seats = seatRepository.findByVenueId(venue.getId());
        if (seats.isEmpty()) {
            throw new ConflictException("Venue has no seats. Generate seats first.");
        }

        Show show = new Show();
        show.setEvent(event);
        show.setVenue(venue);
        show.setStartTime(request.startTime());
        show.setPrice(request.price());
        Show savedShow = showRepository.save(show);

        List<ShowSeat> showSeats = new ArrayList<>();
        for (Seat seat : seats) {
            ShowSeat showSeat = new ShowSeat();
            showSeat.setShow(savedShow);
            showSeat.setSeat(seat);
            showSeat.setStatus(ShowSeatStatus.AVAILABLE);
            showSeats.add(showSeat);
        }
        showSeatRepository.saveAll(showSeats);

        log.info("Show created: id={}, eventId={}, venueId={}, seats={}",
                savedShow.getId(), event.getId(), venue.getId(), showSeats.size());
        return ShowMapper.toShowResponse(savedShow);
    }
}