package com.martintalas.eventalertsystem.dto;

import com.martintalas.eventalertsystem.domain.model.EventCategory;
import com.martintalas.eventalertsystem.domain.model.EventSeverity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventResponse {
    private Long id;
    private String title;
    private String description;
    private EventCategory category;
    private EventSeverity severity;
    private LocalDateTime timestamp;
}
