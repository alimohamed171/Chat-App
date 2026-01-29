package com.iti.jets.server.dao.chat;

import com.iti.jets.common.enums.ChatType;
import com.iti.jets.server.model.entity.MessageEntity;

import java.util.List;
import java.util.Optional;

public interface IChatDAO {
    Optional<Integer> findDirectChatId(int userA, int userB);

    int createDirectChat(int userA, int userB);

    List<MessageEntity> getMessages(int chatId);

    boolean sendMessage(MessageEntity message);

    List<Integer> getChatUsers(int senderId, int chatId);

    Optional<ChatType> getChatType(int chatId);
}
