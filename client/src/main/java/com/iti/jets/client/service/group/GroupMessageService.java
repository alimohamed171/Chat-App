package com.iti.jets.client.service.group;

import com.iti.jets.client.network.RmiManager;
import com.iti.jets.client.util.helper.AlertFactory;
import com.iti.jets.client.util.helper.SessionManager;
import com.iti.jets.client.util.ui.EmptyStates;
import com.iti.jets.client.util.ui.FileDownloadUtil;
import com.iti.jets.client.util.ui.ProfilePicUtil;
import com.iti.jets.common.dto.model.GroupChatDTO;
import com.iti.jets.common.dto.model.MessageDTO;
import com.iti.jets.common.dto.model.MessageFormatDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
import com.iti.jets.common.enums.MessageType;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.rmi.RemoteException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class GroupMessageService {

    private final ScrollPane messageScrollPane;
    private final VBox messageList;

    public GroupMessageService(VBox messageList, ScrollPane messageScrollPane) {
        this.messageList = messageList;
        this.messageScrollPane = messageScrollPane;
    }

    /**
     * Loads messages for a group chat
     */
    public int loadMessagesForGroup(GroupChatDTO group) {
        messageList.getChildren().clear();

        try {
            BaseResponseWithListData<MessageDTO> response =
                    RmiManager.getInstance()
                            .getGroupChatService()
                            .openGroupChat(
                                    group.getGroupId(),
                                    SessionManager.getCurrentUser().getUserId()
                            );

            if (!response.isSuccess() || response.getData() == null) {
                EmptyStates.showEmptyGroupConversationState(group.getGroupName(), messageList);
                return -1;
            }

            int currentUserId = SessionManager.getCurrentUser().getUserId();
            int selectedChatId = group.getChatId();

            boolean hasMessages = false;
            for (MessageDTO message : response.getData()) {
                if (message.getContent() == null) continue;

                if (!hasMessages) {
                    EmptyStates.hideEmptyState(messageList,null, true);
                    hasMessages = true;
                }

                boolean sentByMe = message.getSenderId() == currentUserId;
                if (message.getMessageType() == MessageType.TEXT) {
                    addGroupMessage(message, sentByMe);
                }else{
                    addGroupFileMessage(message, sentByMe);
                }
            }

            if (!hasMessages) {
                EmptyStates.showEmptyGroupConversationState(group.getGroupName(), messageList);
            }

            // scroll to bottom after loading all messages
            messageScrollPane.setVvalue(1.0);

            return selectedChatId;
        } catch (RemoteException e) {
            AlertFactory.showError("Connection Error: Failed to connect to server");
        }
        return -1;
    }

    /**
     * Adds a message to the group chat with sender information
     */
    public void addGroupMessage(MessageDTO message, boolean sentByMe) {
        EmptyStates.hideEmptyState(messageList,null, true);
        VBox messageContainer = new VBox(2);
        messageContainer.setMaxWidth(550);
        messageContainer.setAlignment(sentByMe ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

        // For received messages in group, show sender info
        if (!sentByMe) {
            HBox senderInfo = createSenderInfo(message);
            messageContainer.getChildren().add(senderInfo);
        }

        // Message bubble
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
        applyMessageFormatting(message, messageLabel, bubble);

        Label timeLabel = new Label(formatTime(message.getSentAt()));
        timeLabel.getStyleClass().add("message-time");

        bubble.getChildren().addAll(messageLabel, timeLabel);
        messageContainer.getChildren().add(bubble);

        HBox wrapper = new HBox(messageContainer);
        wrapper.setAlignment(sentByMe ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        wrapper.setPadding(new Insets(4, 16, 4, 16));

        messageList.getChildren().add(wrapper);
    }

    public void addGroupFileMessage(MessageDTO message, boolean sentByMe) {

        EmptyStates.hideEmptyState(messageList,null, true);

        VBox messageContainer = new VBox(2);
        messageContainer.setMaxWidth(550);
        messageContainer.setAlignment(sentByMe ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

        // Sender info (ONLY for received messages)
        if (!sentByMe) {
            HBox senderInfo = createSenderInfo(message);
            messageContainer.getChildren().add(senderInfo);
        }

        // Message bubble
        VBox bubble = new VBox(6);
        bubble.setMaxWidth(500);
        bubble.setAlignment(sentByMe ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        bubble.getStyleClass().add(
                sentByMe ? "message-container-sent" : "message-container-received"
        );

        // File content
        HBox fileContent = new HBox(10);
        fileContent.setAlignment(Pos.CENTER_LEFT);
        fileContent.setPadding(new Insets(10));
        fileContent.getStyleClass().add("file-content-wrapper");

        Label fileIcon = new Label("📁");
        fileIcon.setStyle("-fx-font-size: 24px;");

        Label fileNameLabel = new Label(message.getContent());
        fileNameLabel.setWrapText(true);
        fileNameLabel.setStyle(
                "-fx-font-weight: bold; -fx-underline: true; -fx-cursor: hand;"
        );

        fileNameLabel.setOnMouseClicked(e -> FileDownloadUtil.handleFileDownload(message));

        fileContent.getChildren().addAll(fileIcon, fileNameLabel);

        // Time
        Label timeLabel = new Label(formatTime(message.getSentAt()));
        timeLabel.getStyleClass().add("message-time");

        bubble.getChildren().addAll(fileContent, timeLabel);
        messageContainer.getChildren().add(bubble);

        // Wrapper
        HBox wrapper = new HBox(messageContainer);
        wrapper.setAlignment(sentByMe ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        wrapper.setPadding(new Insets(4, 16, 4, 16));

        messageList.getChildren().add(wrapper);
        messageScrollPane.setVvalue(1.0);
    }

    /**
     * Creates sender info with avatar and name for group messages
     */
    private HBox createSenderInfo(MessageDTO message) {
        HBox senderBox = new HBox(8);
        senderBox.setAlignment(Pos.CENTER_LEFT);
        senderBox.setPadding(new Insets(4, 0, 2, 0));

        // Get sender info from message
        String senderName = getSenderName(message);
        String profilePicPath = getSenderProfilePic(message);

        // Small avatar (24x24)
        Node avatar = ProfilePicUtil.createAvatar(senderName, profilePicPath, 24);

        Label nameLabel = new Label(senderName);
        nameLabel.getStyleClass().add("group-sender-name");
        nameLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #666; -fx-font-weight: bold;");

        senderBox.getChildren().addAll(avatar, nameLabel);
        return senderBox;
    }

    /**
     * Gets sender name from message's sender object
     */
    private String getSenderName(MessageDTO message) {
        if (message.getSender() != null && message.getSender().getUserName() != null) {
            return message.getSender().getUserName();
        }
        // Fallback
        return "User " + message.getSenderId();
    }

    /**
     * Gets sender profile picture path from message's sender object
     */
    private String getSenderProfilePic(MessageDTO message) {
        if (message.getSender() != null) {
            return message.getSender().getProfilePicturePath();
        }
        return null;
    }

    private void applyMessageFormatting(MessageDTO message, Label messageLabel, VBox bubble) {
        if (message.getMessageFormat() == null) return;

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

    private String formatTime(LocalDateTime time) {
        if (time == null) return "";
        return time.format(DateTimeFormatter.ofPattern("h:mm a"));
    }

    public void performSendingGroupMessage(MessageDTO message) {
        new Thread(() -> {
            try {
                BaseResponse<Void> response = RmiManager.getInstance()
                        .getGroupChatService()
                        .sendGroupMessage(message);

                if (!response.isSuccess()) {
                    Platform.runLater(() ->
                            AlertFactory.showError("Failed to send message: " + response.getMessage())
                    );
                }
            } catch (RemoteException e) {
                Platform.runLater(() ->
                        AlertFactory.showError("Connection error: Cannot reach server")
                );
            }
        }).start();
    }
}