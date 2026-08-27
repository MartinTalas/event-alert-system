package com.martintalas.eventalertsystem.service;

import com.martintalas.eventalertsystem.domain.model.Event;
import com.martintalas.eventalertsystem.domain.model.User;

public interface NotificationService {
    void sendNotification(User user, Event event);
}
