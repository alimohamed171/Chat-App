package com.iti.jets.server.model.joins;


import com.iti.jets.common.enums.MessageType;
import java.time.LocalDateTime;

public class MessageWithUserEntity {
    private int messageId;
    private int chatId;
    private int senderId;
    private MessageType messageType;
    private String content;
    private String filePath;
    private boolean seen;
    private LocalDateTime sentAt;
    private String messageFormat;

    // User fields
    private String senderName;
    private String senderProfilePicture;

    // Constructors, getters, and setters
    public MessageWithUserEntity() {}

    // Add all getters and setters here

    public MessageWithUserEntity(int messageId, int chatId, int senderId, MessageType messageType, String content, String filePath, boolean seen, LocalDateTime sentAt, String messageFormat, String senderName, String senderProfilePicture) {
        this.messageId = messageId;
        this.chatId = chatId;
        this.senderId = senderId;
        this.messageType = messageType;
        this.content = content;
        this.filePath = filePath;
        this.seen = seen;
        this.sentAt = sentAt;
        this.messageFormat = messageFormat;
        this.senderName = senderName;
        this.senderProfilePicture = senderProfilePicture;
    }

    public int getMessageId() {
        return messageId;
    }

    public void setMessageId(int messageId) {
        this.messageId = messageId;
    }

    public int getChatId() {
        return chatId;
    }

    public void setChatId(int chatId) {
        this.chatId = chatId;
    }

    public int getSenderId() {
        return senderId;
    }

    public void setSenderId(int senderId) {
        this.senderId = senderId;
    }

    public MessageType getMessageType() {
        return messageType;
    }

    public void setMessageType(MessageType messageType) {
        this.messageType = messageType;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public boolean isSeen() {
        return seen;
    }

    public void setSeen(boolean seen) {
        this.seen = seen;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }

    public String getMessageFormat() {
        return messageFormat;
    }

    public void setMessageFormat(String messageFormat) {
        this.messageFormat = messageFormat;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getSenderProfilePicture() {
        return senderProfilePicture;
    }

    public void setSenderProfilePicture(String senderProfilePicture) {
        this.senderProfilePicture = senderProfilePicture;
    }
}