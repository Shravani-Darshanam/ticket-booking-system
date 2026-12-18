package com.shravani.ticketbooking.repository;

import com.shravani.ticketbooking.model.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EventRepository extends JpaRepository<Event, Long> {

    @Query("""
            SELECT e FROM Event e
            WHERE (:city IS NULL OR e.city = :city)
              AND (:category IS NULL OR e.category = :category)
              AND (:language IS NULL OR e.language = :language)
              AND (:q IS NULL OR LOWER(e.title) LIKE LOWER(CONCAT('%', :q, '%')))
            """)
    Page<Event> search(@Param("city") String city,
                       @Param("category") String category,
                       @Param("language") String language,
                       @Param("q") String q,
                       Pageable pageable);
}