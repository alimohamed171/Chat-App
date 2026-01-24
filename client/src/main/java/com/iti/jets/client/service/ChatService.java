package com.iti.jets.client.service;

import com.iti.jets.client.network.RmiManager;
import com.iti.jets.client.util.AlertFactory;
import com.iti.jets.client.util.SessionManager;
import com.iti.jets.common.dto.model.MessageDTO;
import com.iti.jets.common.dto.model.MessageFormatDTO;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
import com.iti.jets.common.dto.response.ChatContactDTO;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.rmi.RemoteException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ChatService {
    public void loadMessagesForContact(ChatContactDTO contact, VBox messageList, ScrollPane messageScrollPane) {
        messageList.getChildren().clear();

        try {
            BaseResponseWithListData<MessageDTO> response =
                    RmiManager.getInstance()
                            .getChatService()
                            .openDirectChat(
                                    SessionManager.getCurrentUser().getUserId(),
                                    contact.getUser().getUserId()
                            );

            if (!response.isSuccess() || response.getData() == null) {
                return;
            }

            int currentUserId = SessionManager.getCurrentUser().getUserId();

            for (MessageDTO message : response.getData()) {
                boolean sentByMe = message.getSenderId() == currentUserId;
                addMessage(message, sentByMe, messageList);
            }

            // scroll to bottom after loading all messages
            messageScrollPane.setVvalue(1.0);

        } catch (RemoteException e) {
            AlertFactory.showError("Connection Error: Failed to connect to server");
        }
    }

    public void addMessage(MessageDTO message, boolean sentByMe, VBox messageList) {
        VBox bubble = new VBox(4);
        bubble.setMaxWidth(500);
        bubble.setAlignment(sentByMe ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        bubble.getStyleClass().add(
                sentByMe ? "message-container-sent" : "message-container-received"
        );

        String content = message.getContent();

        // Add emoji if exists
        if (message.getMessageFormat() != null && message.getMessageFormat().getEmoji() != null) {
            content = message.getMessageFormat().getEmoji() + " " + content;
        }

        Label messageLabel = new Label(content);
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(450);
        messageLabel.getStyleClass().add(
                sentByMe ? "message-sent" : "message-received"
        );

        // Apply formatting if exists
        if (message.getMessageFormat() != null) {
            MessageFormatDTO format = message.getMessageFormat();
            StringBuilder style = new StringBuilder();

            if (format.getFontFamily() != null) {
                style.append("-fx-font-family: ").append(format.getFontFamily()).append(";");
            }
            if (format.getFontSize() > 0) {
                style.append("-fx-font-size: ").append(format.getFontSize()).append("px;");
            }
            if (format.getFontColor() != null) {
                messageLabel.setTextFill(Color.web(format.getFontColor()));
            }
            if (format.isBold()) {
                style.append("-fx-font-weight: bold;");
            }
            if (format.isItalic()) {
                style.append("-fx-font-style: italic;");
            }
            if (format.isUnderline()) {
                messageLabel.setUnderline(true);
            }

            messageLabel.setStyle(style.toString());

            // Apply background color to bubble
            if (format.getBackgroundColor() != null) {
                bubble.setStyle("-fx-background-color: " + format.getBackgroundColor() + "; -fx-background-radius: 8;");
            }
        }

        Label timeLabel = new Label(formatTime(message.getSentAt()));
        timeLabel.getStyleClass().add("message-time");

        bubble.getChildren().addAll(messageLabel, timeLabel);

        HBox wrapper = new HBox(bubble);
        wrapper.setAlignment(sentByMe ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        wrapper.setPadding(new Insets(4, 16, 4, 16));

        messageList.getChildren().add(wrapper);

        System.out.println(content);
        System.out.println(messageLabel);

    }


    private String formatTime(LocalDateTime time) {
        if (time == null) return "";
        return time.format(DateTimeFormatter.ofPattern("h:mm a"));
    }
}
