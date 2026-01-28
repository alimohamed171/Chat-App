package com.iti.jets.client.service;

import com.iti.jets.client.network.RmiManager;
import com.iti.jets.client.util.AlertFactory;
import com.iti.jets.client.util.SessionManager;
import com.iti.jets.client.util.ui.EmptyStates;
import com.iti.jets.common.dto.model.MessageDTO;
import com.iti.jets.common.dto.model.MessageFormatDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
import com.iti.jets.common.dto.response.ChatContactDTO;
import com.iti.jets.common.enums.MessageType;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.RandomAccessFile;
import java.rmi.RemoteException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MessageService {

    private final ScrollPane messageScrollPane;
    private final VBox messageList;

    public MessageService(VBox messageList, ScrollPane messageScrollPane) {
        this.messageList = messageList;
        this.messageScrollPane = messageScrollPane;
    }

    public int loadMessagesForContact(ChatContactDTO contact) {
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
                EmptyStates.showEmptyConversationState(contact, messageList);
                return -1;
            }

            int currentUserId = SessionManager.getCurrentUser().getUserId();
            int selectedChatId = response.getData().getFirst().getChatId();

            boolean hasMessages = false;
            for (MessageDTO message : response.getData()) {
                if (message.getContent() == null) continue;

                if (!hasMessages) {
                    EmptyStates.hideEmptyConversationState(messageList);
                    hasMessages = true;
                }
                boolean sentByMe = message.getSenderId() == currentUserId;
                if (message.getMessageType() == MessageType.FILE) {
                    addFileMessage(message, sentByMe);
                } else {
                    addMessage(message, sentByMe);
                }
            }

            if (!hasMessages) {
                EmptyStates.showEmptyConversationState(contact, messageList);
            }

            // scroll to bottom after loading all messages
            messageScrollPane.setVvalue(1.0);

            return selectedChatId;
        } catch (RemoteException e) {
            AlertFactory.showError("Connection Error: Failed to connect to server");
        }
        return -1;
    }

    public void addMessage(MessageDTO message, boolean sentByMe) {
        // Hide the empty state if exists
        EmptyStates.hideEmptyConversationState(messageList);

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
    }
    public void addFileMessage(MessageDTO message, boolean sentByMe) {
        EmptyStates.hideEmptyConversationState(messageList);

        VBox bubble = new VBox(4);
        bubble.setMaxWidth(500);
        bubble.setAlignment(sentByMe ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        bubble.getStyleClass().add(sentByMe ? "message-container-sent" : "message-container-received");

        HBox fileContent = new HBox(10);
        fileContent.setAlignment(Pos.CENTER_LEFT);
        fileContent.setPadding(new Insets(10));
        fileContent.getStyleClass().add("file-content-wrapper");

        Label fileIcon = new Label("📁");
        fileIcon.setStyle("-fx-font-size: 24px;");

        Label fileNameLabel = new Label(message.getContent());
        fileNameLabel.setWrapText(true);
        fileNameLabel.setStyle("-fx-font-weight: bold; -fx-underline: true; -fx-cursor: hand;");

        fileNameLabel.setOnMouseClicked(event -> {handleFileDownload(message);});

        fileContent.getChildren().addAll(fileIcon, fileNameLabel);

        Label timeLabel = new Label(formatTime(message.getSentAt()));
        timeLabel.getStyleClass().add("message-time");

        bubble.getChildren().addAll(fileContent, timeLabel);

        HBox wrapper = new HBox(bubble);
        wrapper.setAlignment(sentByMe ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        wrapper.setPadding(new Insets(4, 16, 4, 16));

        messageList.getChildren().add(wrapper);

        messageScrollPane.setVvalue(1.0);
    }
    private void handleFileDownload(MessageDTO message) {
        //where to save the file
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Download File");
        fileChooser.setInitialFileName(message.getContent());
        File saveFile = fileChooser.showSaveDialog(null);

        if (saveFile != null) {
            new Thread(() -> {
                try (RandomAccessFile raf = new RandomAccessFile(saveFile, "rw")) {
                    long offset = 0;
                    int chunkSize = 1024 * 1024;
                    byte[] chunk;

                    do {
                        chunk = RmiManager.getInstance()
                                .getChatService()
                                .downloadFileChunk(message.getFilePath(), offset, chunkSize);

                        if (chunk != null) {
                            raf.write(chunk);
                            offset += chunk.length;
                        }
                    } while (chunk != null && chunk.length == chunkSize);

                    Platform.runLater(() -> AlertFactory.showSuccess("Download finished: " + saveFile.getName()));

                } catch (Exception e) {
                    e.printStackTrace();
                    Platform.runLater(() -> AlertFactory.showError("Download failed: " + e.getMessage()));
                }
            }).start();
        }
    }


    private String formatTime(LocalDateTime time) {
        if (time == null) return "";
        return time.format(DateTimeFormatter.ofPattern("h:mm a"));
    }

    public void performSendingMessage(MessageDTO message) {
        try {
            BaseResponse<Void> response = RmiManager.getInstance()
                    .getChatService()
                    .sendMessage(message, false);

            if (!response.isSuccess()) {
                AlertFactory.showError("Failed to send message: " + response.getMessage());
            }
        } catch (RemoteException e) {
            AlertFactory.showError("Connection error: Cannot reach server");
        }
    }
}
