package com.martintalas.eventalertsystem.service;

import com.martintalas.eventalertsystem.domain.model.EventCategory;
import com.martintalas.eventalertsystem.domain.model.EventSeverity;
import com.martintalas.eventalertsystem.dto.CreateEventRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
@RequiredArgsConstructor
@Slf4j
public class ScheduledEventGenerator {

    private final EventProcessingService eventProcessingService;
    private final Random random = new Random();

    @Scheduled(fixedRate = 20000)
    public void generateScheduledEvent() {
        int eventChoice = random.nextInt(3);
        CreateEventRequest request;

        switch (eventChoice) {
            case 0:
                request = new CreateEventRequest();
                request.setSource("Scheduler");
                request.setCategory(EventCategory.NEWS);
                request.setSeverity(EventSeverity.INFO);
                request.setMessage("New product announcement from TechCorp");
                break;
            case 1:
                request = new CreateEventRequest();
                request.setSource("Scheduler");
                request.setCategory(EventCategory.MARKET);
                request.setSeverity(EventSeverity.WARNING);
                request.setMessage("Stock price volatility detected in technology sector");
                break;
            case 2:
            default:
                request = new CreateEventRequest();
                request.setSource("Scheduler");
                request.setCategory(EventCategory.DISASTER);
                request.setSeverity(EventSeverity.CRITICAL);
                request.setMessage("Major earthquake detected in Pacific region");
                break;
        }

        try {
            eventProcessingService.processEvent(request);
            log.info("Successfully generated and processed scheduled event: category={}, severity={}",
                    request.getCategory(), request.getSeverity());
        } catch (Exception e) {
            log.error("Failed to process scheduled event", e);
        }
    }
}
