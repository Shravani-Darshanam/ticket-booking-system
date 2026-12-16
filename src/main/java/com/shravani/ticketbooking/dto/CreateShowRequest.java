package com.shravani.ticketbooking.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CreateShowRequest(Long eventId, Long venueId, LocalDateTime startTime, BigDecimal price) {
}