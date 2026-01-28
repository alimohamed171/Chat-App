package com.iti.jets.common.rmi.server;

import com.iti.jets.common.dto.model.MessageDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.BaseResponseWithListData;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface IChatService extends Remote {

    BaseResponseWithListData<MessageDTO> openDirectChat(int userA, int userB) throws RemoteException;
    BaseResponse<Void> sendMessage(MessageDTO message, boolean isGroup) throws RemoteException;
}
