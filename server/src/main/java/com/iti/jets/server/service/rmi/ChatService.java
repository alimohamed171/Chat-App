package com.iti.jets.server.service.rmi;


import com.iti.jets.common.dto.model.MessageDTO;
import com.iti.jets.common.dto.request.UpdateStatusRequestDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
import com.iti.jets.common.rmi.server.IChatService;
import com.iti.jets.server.service.business.ChatBusinessService;
import com.iti.jets.server.util.ClientManager;
import com.iti.jets.server.util.ResponseFactory;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class ChatService extends UnicastRemoteObject implements IChatService {

    private final ChatBusinessService chatBusinessService;
    private final ClientManager clientManager;

    public ChatService(ChatBusinessService chatBusinessService) throws RemoteException {
        this.chatBusinessService = chatBusinessService;
        this.clientManager = ClientManager.getInstance();
    }

    @Override
    public BaseResponseWithListData<MessageDTO> openDirectChat(int userA, int userB) throws RemoteException {
        return chatBusinessService.handleOpenDirectChat(userA, userB);
    }

    @Override
    public BaseResponse<Void> sendMessage(MessageDTO message, boolean isGroup) throws RemoteException {
        BaseResponseWithListData<Integer> res = chatBusinessService.handleSendMessage(message);

        if(res.isSuccess()){
            for(Integer receiverId : res.getData()){
                clientManager.notifyMessageReceived(receiverId, message, isGroup);
            }
            return ResponseFactory.successResponse(null, res.getMessage());
        }else{
            return ResponseFactory.failureResponse(res.getMessage());
        }
    }
}
