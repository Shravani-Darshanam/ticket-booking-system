package com.shravani.ticketbooking.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ShowResponse(Long id, EventResponse event, VenueResponse venue,
                           LocalDateTime startTime, BigDecimal price) {
}