package com.martintalas.eventalertsystem.service;

import com.martintalas.eventalertsystem.domain.model.AlertRule;
import com.martintalas.eventalertsystem.domain.model.ChannelType;
import com.martintalas.eventalertsystem.domain.model.Event;
import com.martintalas.eventalertsystem.domain.model.NotificationLog;
import com.martintalas.eventalertsystem.domain.model.NotificationStatus;
import com.martintalas.eventalertsystem.dto.CreateEventRequest;
import com.martintalas.eventalertsystem.dto.EventResponse;
import com.martintalas.eventalertsystem.repository.AlertRuleRepository;
import com.martintalas.eventalertsystem.repository.EventRepository;
import com.martintalas.eventalertsystem.repository.NotificationLogRepository;
import com.martintalas.eventalertsystem.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EventProcessingServiceImpl implements EventProcessingService {

    private final EventRepository eventRepository;
    private final AlertRuleRepository alertRuleRepository;
    private final NotificationLogRepository notificationLogRepository;
    private final UserRepository userRepository;
    private final SlackNotificationServiceImpl slackNotificationService;
    private final EmailNotificationServiceImpl emailNotificationService;

    @Override
    @Transactional
    public EventResponse processEvent(CreateEventRequest request) {
        Event event = new Event();
        event.setTitle(request.getSource());
        event.setDescription(request.getMessage());
        event.setCategory(request.getCategory());
        event.setSeverity(request.getSeverity());
        event.setTimestamp(LocalDateTime.now());

        Event savedEvent = eventRepository.save(event);

        List<AlertRule> categoryRules = alertRuleRepository.findEnabledRulesByCategory(savedEvent.getCategory());

        List<AlertRule> matchingRules = categoryRules.stream()
                .filter(rule -> rule.getMinSeverity().ordinal() <= savedEvent.getSeverity().ordinal())
                .toList();

        for (AlertRule rule : matchingRules) {
            userRepository.findById(rule.getUserId()).ifPresent(user -> {
                ChannelType channelUsed;
                NotificationService notificationService;

                if (rule.getChannel() == ChannelType.SLACK) {
                    if (user.getSlackWebhookUrl() != null && !user.getSlackWebhookUrl().isBlank()) {
                        channelUsed = ChannelType.SLACK;
                        notificationService = slackNotificationService;
                    } else {
                        channelUsed = ChannelType.EMAIL;
                        notificationService = emailNotificationService;
                    }
                } else {
                    channelUsed = ChannelType.EMAIL;
                    notificationService = emailNotificationService;
                }

                notificationService.sendNotification(user, savedEvent);

                NotificationLog notificationLog = new NotificationLog();
                notificationLog.setEventId(savedEvent.getId());
                notificationLog.setUserId(rule.getUserId());
                notificationLog.setChannel(channelUsed);
                notificationLog.setStatus(NotificationStatus.SUCCESS);
                notificationLog.setSentAt(LocalDateTime.now());
                notificationLogRepository.save(notificationLog);
            });
        }

        return new EventResponse(
                savedEvent.getId(),
                savedEvent.getTitle(),
                savedEvent.getDescription(),
                savedEvent.getCategory(),
                savedEvent.getSeverity(),
                savedEvent.getTimestamp()
        );
    }
}
