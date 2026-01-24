package com.iti.jets.server.service.business;

import com.iti.jets.common.dto.model.MessageDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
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

    public BaseResponse<Void> handleSendDirectMessage(MessageDTO message) {
        if(message == null){
            return ResponseFactory.failureResponse("Empty message");
        }

        if(message.getContent() == null){
            return ResponseFactory.failureResponse("Empty message content");
        }

        boolean isSaved = chatDao.sendMessage(MessageMapper.INSTANCE.toMessageEntity(message));

        if(isSaved){
            return ResponseFactory.successResponse(null,"Message sent successfully");
        }else{
            return ResponseFactory.failureResponse("Can't sent message");
        }
    }
}
