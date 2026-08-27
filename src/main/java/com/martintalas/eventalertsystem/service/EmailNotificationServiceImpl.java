package com.martintalas.eventalertsystem.service;

import com.martintalas.eventalertsystem.domain.model.Event;
import com.martintalas.eventalertsystem.domain.model.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailNotificationServiceImpl implements NotificationService {

    @Override
    public void sendNotification(User user, Event event) {
        log.info("Sending Email notification to user: {}, email: {}, event severity: {}, event title: {}",
                user.getName(), user.getEmail(), event.getSeverity(), event.getTitle());
    }
}
