package com.iti.jets.client.util.ui;

import com.iti.jets.client.service.profile.NotificationItem;

import java.util.ArrayList;
import java.util.List;

public class NotificationService {

    private static final List<NotificationItem> notifications = new ArrayList<>();

    public static void add(String message) {
        notifications.add(0, new NotificationItem(message));
    }

    public static List<NotificationItem> getAll() {
        return notifications;
    }

    public static void clear() {
        notifications.clear();
    }

    public static void remove(NotificationItem n) {
        notifications.remove(n);
    }

    public static boolean hasUnread() {
        return !notifications.isEmpty();
    }
}
