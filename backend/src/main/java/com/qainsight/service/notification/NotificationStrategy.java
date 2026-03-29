package com.qainsight.service.notification;

public interface NotificationStrategy {

    void send(String title, String message);

    String getType();
}
