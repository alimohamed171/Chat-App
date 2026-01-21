package com.iti.jets.server.model.entity;

import com.iti.jets.common.enums.ChatType;

public class ChatRoomEntity {

    private int chatId;
    private ChatType chatType = ChatType.DIRECT;

    public ChatRoomEntity() {}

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
