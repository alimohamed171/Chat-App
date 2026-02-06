package com.iti.jets.server.service.business;

import com.iti.jets.common.dto.model.MessageDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
import com.iti.jets.common.enums.ChatType;
import com.iti.jets.server.dao.chat.IChatDAO;
import com.iti.jets.server.mapper.MessageMapper;
import com.iti.jets.server.model.entity.MessageEntity;
import com.iti.jets.server.util.ResponseFactory;

import java.util.List;
import java.util.Optional;

public class ChatBusinessService {
    private final IChatDAO chatDao;

    public ChatBusinessService(IChatDAO chatDao) {
        this.chatDao = chatDao;
    }

    public BaseResponseWithListData<MessageDTO> handleOpenDirectChat(int userA, int userB) {

        Optional<Integer> optionalChatId = chatDao.findDirectChatId(userA, userB);
        int chatId = optionalChatId.orElseGet(() ->
                chatDao.createDirectChat(userA, userB));

        List<MessageEntity> messageEntities = chatDao.getMessages(chatId);

        return ResponseFactory.successResponseWithListData(
                MessageMapper.INSTANCE.toDtoList(messageEntities),
                "Messages loaded successfully");
    }

    public BaseResponseWithListData<Integer> handleSendMessage(MessageDTO message) {
        if(message == null){
            return ResponseFactory.failureResponseWithListData("Empty message");
        }

        if(message.getContent() == null){
            return ResponseFactory.failureResponseWithListData("Empty message content");
        }

        boolean isSaved = chatDao.sendMessage(MessageMapper.INSTANCE.toMessageEntity(message));
        List<Integer> receivers = chatDao.getChatUsers(message.getSenderId(), message.getChatId());

        if(isSaved){
            return ResponseFactory.successResponseWithListData(receivers,"Message sent successfully");
        }else{
            return ResponseFactory.failureResponseWithListData("Can't sent message");
        }
    }

    public BaseResponse<ChatType> getChatTypeLogic(int chatId) {
        Optional<ChatType> oChatType = chatDao.getChatType(chatId);
        if(oChatType.isEmpty()){
            return ResponseFactory.failureResponse("Chat ID not found");
        }
        return ResponseFactory.successResponse(oChatType.get(), "Chat type is retrieved successfully");
    }
}
