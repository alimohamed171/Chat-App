package com.iti.jets.client.util.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Label;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public final class TimeUtil {

    public static String formatMessageTime(LocalDateTime time) {
        if (time == null) return "";

        LocalDateTime now = LocalDateTime.now();
        long daysBetween = ChronoUnit.DAYS.between(time.toLocalDate(), now.toLocalDate());

        if (daysBetween == 0) {
            // Today - show time
            return time.format(DateTimeFormatter.ofPattern("h:mm a"));
        } else if (daysBetween == 1) {
            // Yesterday
            return "Yesterday";
        } else if (daysBetween < 7) {
            // This week - show day name
            return time.format(DateTimeFormatter.ofPattern("EEE"));
        } else {
            // Older - show date
            return time.format(DateTimeFormatter.ofPattern("MM/dd"));
        }
    }

    public static Label createTimeLabel(LocalDateTime lastMessageTime) {
        Label timeLabel = new Label();
        timeLabel.getStyleClass().add("contact-time");
        timeLabel.setMinWidth(50);
        timeLabel.setAlignment(Pos.CENTER_RIGHT);

        if (lastMessageTime != null) {
            timeLabel.setText(formatMessageTime(lastMessageTime));
        } else {
            timeLabel.setText("");
        }

        return timeLabel;
    }
}
