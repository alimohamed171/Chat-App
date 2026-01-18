package com.iti.jets.common.dto.model;

import com.iti.jets.common.enums.ChatType;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

public class ChatDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private int chatId;
    private ChatType chatType = ChatType.DIRECT;
    private String chatName;
    private String chatPicture;
    private List<UserDto> participants;
    private MessageDto lastMessage;

    public ChatDto() {}

    public ChatDto(int chatId,
                   ChatType chatType,
                   String chatName,
                   String chatPicture,
                   List<UserDto> participants,
                   MessageDto lastMessage) {

        this.chatId = chatId;
        this.chatType = chatType;
        this.chatName = chatName;
        this.chatPicture = chatPicture;
        this.participants = participants;
        this.lastMessage = lastMessage;
    }

    public int getChatId() { return chatId; }
    public ChatType getChatType() { return chatType; }
    public String getChatName() { return chatName; }
    public String getChatPicture() { return chatPicture; }
    public List<UserDto> getParticipants() { return participants; }
    public MessageDto getLastMessage() { return lastMessage; }

    @Override
    public String toString() {
        return "ChatDto{" +
                "chatId=" + chatId +
                ", chatType=" + chatType +
                ", chatName='" + chatName + '\'' +
                ", chatPicture='" + chatPicture + '\'' +
                ", participants=" + participants +
                ", lastMessage=" + lastMessage +
                '}';
    }
}

