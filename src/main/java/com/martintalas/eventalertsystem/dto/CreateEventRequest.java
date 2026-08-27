package com.martintalas.eventalertsystem.dto;

import com.martintalas.eventalertsystem.domain.model.EventCategory;
import com.martintalas.eventalertsystem.domain.model.EventSeverity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateEventRequest {
    @NotBlank(message = "Source is required")
    private String source;

    @NotNull(message = "Category is required")
    private EventCategory category;

    @NotNull(message = "Severity is required")
    private EventSeverity severity;

    @NotBlank(message = "Message is required")
    private String message;
}
