package com.iti.jets.server.service.rmi;


import com.iti.jets.common.dto.model.MessageDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
import com.iti.jets.common.rmi.server.IChatService;
import com.iti.jets.server.service.business.ChatBusinessService;

import javax.rmi.ssl.SslRMIClientSocketFactory;
import javax.rmi.ssl.SslRMIServerSocketFactory;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class ChatService extends UnicastRemoteObject implements IChatService {

    private final ChatBusinessService chatBusinessService;

    public ChatService(ChatBusinessService chatBusinessService) throws RemoteException {
        super(0,new SslRMIClientSocketFactory(),
                new SslRMIServerSocketFactory());
        this.chatBusinessService = chatBusinessService;
    }

    @Override
    public BaseResponseWithListData<MessageDTO> openDirectChat(int userA, int userB) throws RemoteException {
        return chatBusinessService.handleOpenDirectChat(userA, userB);
    }

    @Override
    public BaseResponse<Void> sendMessage(MessageDTO message) throws RemoteException {
        return chatBusinessService.handleSendDirectMessage(message);
    }
}
