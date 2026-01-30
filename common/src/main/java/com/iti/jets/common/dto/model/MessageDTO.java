package com.iti.jets.common.dto.model;

import com.iti.jets.common.enums.MessageType;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

public class MessageDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private int messageId;
    private int chatId;
    private int senderId;
    private MessageType messageType = MessageType.TEXT;
    private String content;
    private String filePath;
    private boolean seen;
    private LocalDateTime sentAt;
    private MessageFormatDTO messageFormat;
    private UserDTO sender;

    public UserDTO getSender() {
        return sender;
    }

    public void setSender(UserDTO sender) {
        this.sender = sender;
    }

    public MessageDTO() {}

    public MessageDTO(int messageId,
                      int chatId,
                      int senderId,
                      MessageType messageType,
                      String content,
                      String filePath,
                      boolean seen,
                      LocalDateTime sentAt,
                      MessageFormatDTO messageFormat) {

        this.messageId = messageId;
        this.chatId = chatId;
        this.senderId = senderId;
        this.messageType = messageType;
        this.content = content;
        this.filePath = filePath;
        this.seen = seen;
        this.sentAt = sentAt;
        this.messageFormat = messageFormat;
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

    public MessageFormatDTO getMessageFormat() {
        return messageFormat;
    }

    public void setMessageFormat(MessageFormatDTO messageFormat) {
        this.messageFormat = messageFormat;
    }

    @Override
    public String toString() {
        return "MessageDTO{" +
                "messageId=" + messageId +
                ", chatId=" + chatId +
                ", senderId=" + senderId +
                ", messageType=" + messageType +
                ", content='" + content + '\'' +
                ", filePath='" + filePath + '\'' +
                ", seen=" + seen +
                ", sentAt=" + sentAt +
                ", messageFormat=" + messageFormat +
                ", sender=" + sender +
                '}';
    }
}
