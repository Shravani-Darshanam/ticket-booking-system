package com.shravani.ticketbooking.service;

import com.shravani.ticketbooking.dto.CreateShowRequest;
import com.shravani.ticketbooking.dto.ShowResponse;
import com.shravani.ticketbooking.dto.ShowSeatResponse;
import com.shravani.ticketbooking.mappers   .ShowMapper;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ShowService {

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

    public Optional<ShowResponse> getShowById(Long id) {
        return showRepository.findById(id).map(ShowMapper::toShowResponse);
    }

    public boolean showExists(Long id) {
        return showRepository.existsById(id);
    }

    public boolean eventExists(Long eventId) {
        return eventRepository.existsById(eventId);
    }

    public boolean venueExists(Long venueId) {
        return venueRepository.existsById(venueId);
    }

    public boolean venueHasSeats(Long venueId) {
        return seatRepository.existsByVenueId(venueId);
    }

    public List<ShowSeatResponse> getShowSeats(Long showId) {
        return showSeatRepository.findByShowIdOrderBySeatRowLabelAscSeatSeatNumberAsc(showId).stream()
                .map(ShowMapper::toShowSeatResponse)
                .toList();
    }

    @Transactional
    public ShowResponse createShow(CreateShowRequest request) {
        Event event = eventRepository.findById(request.eventId()).orElseThrow();
        Venue venue = venueRepository.findById(request.venueId()).orElseThrow();

        Show show = new Show();
        show.setEvent(event);
        show.setVenue(venue);
        show.setStartTime(request.startTime());
        show.setPrice(request.price());
        Show savedShow = showRepository.save(show);

        List<Seat> seats = seatRepository.findByVenueId(venue.getId());
        List<ShowSeat> showSeats = new ArrayList<>();
        for (Seat seat : seats) {
            ShowSeat showSeat = new ShowSeat();
            showSeat.setShow(savedShow);
            showSeat.setSeat(seat);
            showSeat.setStatus(ShowSeatStatus.AVAILABLE);
            showSeats.add(showSeat);
        }
        showSeatRepository.saveAll(showSeats);

        return ShowMapper.toShowResponse(savedShow);
    }
}