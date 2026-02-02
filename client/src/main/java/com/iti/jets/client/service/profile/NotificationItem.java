package com.iti.jets.client.service.profile;

import java.time.LocalDateTime;

public class NotificationItem {
    private final String message;
    private final LocalDateTime time;

    public NotificationItem(String message) {
        this.message = message;
        this.time = LocalDateTime.now();
    }

    public String getMessage() { return message; }
    public LocalDateTime getTime() { return time; }
}
