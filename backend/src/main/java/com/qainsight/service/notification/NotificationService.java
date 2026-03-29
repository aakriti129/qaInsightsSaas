package com.qainsight.service.notification;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class NotificationService {

    private final List<NotificationStrategy> strategies;

    public NotificationService(List<NotificationStrategy> strategies) {
        this.strategies = strategies != null ? strategies : List.of();
        log.info("Notification service initialized with {} strategies", this.strategies.size());
    }

    public void notifyAll(String title, String message) {
        for (NotificationStrategy strategy : strategies) {
            try {
                strategy.send(title, message);
            } catch (Exception e) {
                log.error("Notification via {} failed: {}", strategy.getType(), e.getMessage());
            }
        }
    }
}
