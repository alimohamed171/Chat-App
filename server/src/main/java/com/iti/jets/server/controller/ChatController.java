package com.iti.jets.server.controller;

import com.iti.jets.common.model.dto.response.BaseResponse;
import com.iti.jets.common.rmi.IChatService;
import com.iti.jets.server.service.ChatService;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class ChatController extends UnicastRemoteObject implements IChatService {

    ChatService chatService;


    public ChatController(ChatService chatService) throws RemoteException{
        this.chatService = chatService;
    }
    @Override
    public BaseResponse<Integer> registerUser() throws RemoteException {
        return chatService.login();

    }
}
