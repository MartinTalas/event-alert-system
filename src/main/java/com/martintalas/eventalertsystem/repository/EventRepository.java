package com.martintalas.eventalertsystem.repository;

import com.martintalas.eventalertsystem.domain.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
}
