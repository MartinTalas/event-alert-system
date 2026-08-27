package com.martintalas.eventalertsystem.controller;

import com.martintalas.eventalertsystem.dto.CreateEventRequest;
import com.martintalas.eventalertsystem.dto.EventResponse;
import com.martintalas.eventalertsystem.service.EventProcessingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class EventController {

    private final EventProcessingService eventProcessingService;

    @PostMapping
    public ResponseEntity<EventResponse> createEvent(@Valid @RequestBody CreateEventRequest request) {
        EventResponse response = eventProcessingService.processEvent(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
