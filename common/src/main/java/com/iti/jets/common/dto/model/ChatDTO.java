package com.iti.jets.common.dto.model;

import com.iti.jets.common.enums.ChatType;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ChatDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private int chatId;
    private ChatType chatType = ChatType.DIRECT;
    private String chatName;
    private String chatPicture;
    private List<UserDTO> participants;   // For DIRECT chats → list contains only the other user
    private MessageDTO lastMessage;
    private int unreadCount;
    private GroupChatDTO groupInfo;  // Only for group chats

    public ChatDTO() {}

    public ChatDTO(int chatId,
                   ChatType chatType,
                   String chatName,
                   String chatPicture,
                   List<UserDTO> participants,
                   MessageDTO lastMessage) {

        this.chatId = chatId;
        this.chatType = chatType;
        this.chatName = chatName;
        this.chatPicture = chatPicture;
        this.participants = participants;
        this.lastMessage = lastMessage;
    }

    public ChatDTO(int chatId,
                   ChatType chatType,
                   String chatName,
                   String chatPicture,
                   List<UserDTO> participants,
                   MessageDTO lastMessage,
                   GroupChatDTO groupInfo) {

        this.chatId = chatId;
        this.chatType = chatType;
        this.chatName = chatName;
        this.chatPicture = chatPicture;
        this.participants = participants;
        this.lastMessage = lastMessage;
        this.groupInfo = groupInfo;
    }

    // Getters and Setters
    public int getChatId() {
        return chatId;
    }

    public void setChatId(Integer chatId) {
        this.chatId = chatId;
    }

    public ChatType getChatType() {
        return chatType;
    }

    public void setChatType(ChatType chatType) {
        this.chatType = chatType;
    }

    public List<UserDTO> getParticipants() {
        return participants;
    }

    public void setParticipants(List<UserDTO> participants) {
        this.participants = participants;
    }

    public MessageDTO getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(MessageDTO lastMessage) {
        this.lastMessage = lastMessage;
    }

    public int getUnreadCount() {
        return unreadCount;
    }

    public void setUnreadCount(int unreadCount) {
        this.unreadCount = unreadCount;
    }

    public GroupChatDTO getGroupInfo() {
        return groupInfo;
    }

    public void setGroupInfo(GroupChatDTO groupInfo) {
        this.groupInfo = groupInfo;
    }

    public void addParticipant(UserDTO user) {
        if (this.participants == null) {
            this.participants = new ArrayList<>();
        }
        this.participants.add(user);
    }

    @Override
    public String toString() {
        return "ChatDTO{" +
                "chatId=" + chatId +
                ", chatType=" + chatType +
                ", chatName='" + chatName + '\'' +
                ", chatPicture='" + chatPicture + '\'' +
                ", participants=" + participants +
                ", lastMessage=" + lastMessage +
                ", unreadCount=" + unreadCount +
                ", groupInfo=" + groupInfo +
                '}';
    }
}

