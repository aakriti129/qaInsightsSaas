package com.qainsight.service.notification;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Slf4j
@Component
@ConditionalOnProperty(name = "app.notification.slack.enabled", havingValue = "true")
public class SlackNotificationStrategy implements NotificationStrategy {

    private final String webhookUrl;
    private final RestTemplate restTemplate;

    public SlackNotificationStrategy(
            @Value("${app.notification.slack.webhook-url}") String webhookUrl) {
        this.webhookUrl = webhookUrl;
        this.restTemplate = new RestTemplate();
    }

    @Override
    public void send(String title, String message) {
        try {
            String payload = String.format("{\"text\": \"*%s*\\n%s\"}", title, message);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> entity = new HttpEntity<>(payload, headers);
            restTemplate.postForEntity(webhookUrl, entity, String.class);
            log.info("Slack notification sent: {}", title);
        } catch (Exception e) {
            log.error("Failed to send Slack notification: {}", e.getMessage());
        }
    }

    @Override
    public String getType() {
        return "SLACK";
    }
}
