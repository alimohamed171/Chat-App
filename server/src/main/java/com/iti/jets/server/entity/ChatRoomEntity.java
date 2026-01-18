package com.iti.jets.server.entity;

import com.iti.jets.common.enums.ChatType;

import java.io.Serial;
import java.io.Serializable;

public class ChatRoomEntity {

    // @Serial
    // private static final long serialVersionUID = 1L;

    private int chatId;
    private ChatType chatType = ChatType.DIRECT;

    public ChatRoomEntity() {
    }

    public ChatRoomEntity(int chatId, ChatType chatType) {
        this.chatId = chatId;
        this.chatType = chatType;
    }

    public int getChatId() {
        return chatId;
    }

    public void setChatId(int chatId) {
        this.chatId = chatId;
    }

    public ChatType getChatType() {
        return chatType;
    }

    public void setChatType(ChatType chatType) {
        this.chatType = chatType;
    }

    @Override
    public String toString() {
        return "ChatRoom{" +
                "chatId=" + chatId +
                ", chatType=" + chatType +
                '}';
    }
}
