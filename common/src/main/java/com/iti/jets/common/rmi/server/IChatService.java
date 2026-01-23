package com.iti.jets.common.rmi.server;

import com.iti.jets.common.dto.model.MessageDTO;
import com.iti.jets.common.dto.response.BaseResponseWithListData;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface IChatService extends Remote {

    BaseResponseWithListData<MessageDTO> openDirectChat(int userA, int userB) throws RemoteException;
}
