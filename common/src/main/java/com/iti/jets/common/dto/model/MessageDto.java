package com.iti.jets.common.dto.model;

import com.iti.jets.common.enums.MessageType;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

public class MessageDto implements Serializable {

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
    private String messageFormat;

    public MessageDto() {}

    public MessageDto(int messageId,
                      int chatId,
                      int senderId,
                      MessageType messageType,
                      String content,
                      String filePath,
                      boolean seen,
                      LocalDateTime sentAt,
                      String messageFormat) {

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

    public int getMessageId() { return messageId; }
    public int getChatId() { return chatId; }
    public int getSenderId() { return senderId; }
    public MessageType getMessageType() { return messageType; }
    public String getContent() { return content; }
    public String getFilePath() { return filePath; }
    public boolean isSeen() { return seen; }
    public LocalDateTime getSentAt() { return sentAt; }
    public String getMessageFormat() { return messageFormat; }

    @Override
    public String toString() {
        return "MessageDto{" +
                "messageId=" + messageId +
                ", chatId=" + chatId +
                ", senderId=" + senderId +
                ", messageType=" + messageType +
                ", content='" + content + '\'' +
                ", filePath='" + filePath + '\'' +
                ", seen=" + seen +
                ", sentAt=" + sentAt +
                ", messageFormat='" + messageFormat + '\'' +
                '}';
    }
}
