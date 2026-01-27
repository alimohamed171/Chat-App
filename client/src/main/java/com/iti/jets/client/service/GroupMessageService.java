package com.iti.jets.client.service;

import com.iti.jets.client.network.RmiManager;
import com.iti.jets.client.util.AlertFactory;
import com.iti.jets.client.util.SessionManager;
import com.iti.jets.client.util.ui.EmptyStates;
import com.iti.jets.client.util.ui.ProfilePicUtil;
import com.iti.jets.common.dto.model.GroupChatDTO;
import com.iti.jets.common.dto.model.MessageDTO;
import com.iti.jets.common.dto.model.MessageFormatDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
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
import java.util.HashMap;
import java.util.Map;

public class GroupMessageService {

    private final ScrollPane messageScrollPane;
    private final VBox messageList;
    private final Map<Integer, String> userNamesCache = new HashMap<>();
    private final Map<Integer, String> userProfilePicsCache = new HashMap<>();

    public GroupMessageService(VBox messageList, ScrollPane messageScrollPane) {
        this.messageList = messageList;
        this.messageScrollPane = messageScrollPane;
    }

    /**
     * Loads messages for a group chat
     */
    public int loadMessagesForGroup(GroupChatDTO group) {
        messageList.getChildren().clear();
        userNamesCache.clear();
        userProfilePicsCache.clear();

        try {
            BaseResponseWithListData<MessageDTO> response =
                    RmiManager.getInstance()
                            .getGroupChatService()
                            .openGroupChat(
                                    group.getGroupId(),
                                    SessionManager.getCurrentUser().getUserId()
                            );

            if (!response.isSuccess() || response.getData() == null) {
                showEmptyGroupConversation(group);
                return -1;
            }

            int currentUserId = SessionManager.getCurrentUser().getUserId();
            int selectedChatId = group.getChatId();

            boolean hasMessages = false;
            for (MessageDTO message : response.getData()) {
                if (message.getContent() == null) continue;

                if (!hasMessages) {
                    EmptyStates.hideEmptyConversationState(messageList);
                    hasMessages = true;
                }

                boolean sentByMe = message.getSenderId() == currentUserId;
                addGroupMessage(message, sentByMe);
            }

            if (!hasMessages) {
                showEmptyGroupConversation(group);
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

    /**
     * Creates sender info with avatar and name for group messages
     */
    private HBox createSenderInfo(MessageDTO message) {
        HBox senderBox = new HBox(8);
        senderBox.setAlignment(Pos.CENTER_LEFT);
        senderBox.setPadding(new Insets(4, 0, 2, 0));

        // Get sender name from cache or message (you may need to add this to MessageDTO)
        String senderName = getSenderName(message.getSenderId());
        String profilePicPath = getSenderProfilePic(message.getSenderId());

        // Small avatar (24x24)
//        Node avatar = ProfilePicUtil.createSmallAvatar(senderName, profilePicPath, 24);

        Label nameLabel = new Label(senderName);
        nameLabel.getStyleClass().add("group-sender-name");
        nameLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #666; -fx-font-weight: bold;");

        senderBox.getChildren().addAll( nameLabel);
        return senderBox;
    }

    /**
     * Gets sender name - this should ideally come from the server
     * For now, we'll use a cache or fetch from contacts
     */
    private String getSenderName(int senderId) {
        // Check cache first
        if (userNamesCache.containsKey(senderId)) {
            return userNamesCache.get(senderId);
        }

        // In a real implementation, you would fetch this from the server
        // For now, return a placeholder
        String name = "User " + senderId;
        userNamesCache.put(senderId, name);
        return name;
    }

    /**
     * Gets sender profile picture path
     */
    private String getSenderProfilePic(int senderId) {
        // Check cache first
        if (userProfilePicsCache.containsKey(senderId)) {
            return userProfilePicsCache.get(senderId);
        }

        // In a real implementation, you would fetch this from the server
        return null;
    }

    /**
     * Caches user information for group members
     */
    public void cacheUserInfo(int userId, String userName, String profilePicPath) {
        userNamesCache.put(userId, userName);
        if (profilePicPath != null) {
            userProfilePicsCache.put(userId, profilePicPath);
        }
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

    private void showEmptyGroupConversation(GroupChatDTO group) {
        VBox emptyState = new VBox(12);
        emptyState.setAlignment(Pos.CENTER);
        emptyState.setPadding(new Insets(40));

        Label icon = new Label("💬");
        icon.setStyle("-fx-font-size: 48px;");

        Label title = new Label("Start the conversation!");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Label subtitle = new Label("Be the first to send a message in " + group.getGroupName());
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #666;");

        emptyState.getChildren().addAll(icon, title, subtitle);
        messageList.getChildren().add(emptyState);
    }

    /**
     * Sends a message in a group chat
     */
    public void performSendingGroupMessage(MessageDTO message) {
        try {
            BaseResponse<Void> response = RmiManager.getInstance()
                    .getGroupChatService()
                    .sendGroupMessage(message);

            if (!response.isSuccess()) {
                AlertFactory.showError("Failed to send message: " + response.getMessage());
            }
        } catch (RemoteException e) {
            AlertFactory.showError("Connection error: Cannot reach server");
        }
    }
}
