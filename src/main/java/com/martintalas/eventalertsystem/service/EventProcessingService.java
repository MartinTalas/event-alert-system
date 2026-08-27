package com.martintalas.eventalertsystem.service;

import com.martintalas.eventalertsystem.dto.CreateEventRequest;
import com.martintalas.eventalertsystem.dto.EventResponse;

public interface EventProcessingService {
    EventResponse processEvent(CreateEventRequest request);
}
