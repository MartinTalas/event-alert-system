package com.martintalas.eventalertsystem.service;

import com.martintalas.eventalertsystem.domain.model.Event;
import com.martintalas.eventalertsystem.domain.model.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SlackNotificationServiceImpl implements NotificationService {

    @Override
    public void sendNotification(User user, Event event) {
        log.info("Sending Slack notification to user: {}, email: {}, webhook: {}, event severity: {}, event title: {}",
                user.getName(), user.getEmail(), user.getSlackWebhookUrl(), event.getSeverity(), event.getTitle());
    }
}
