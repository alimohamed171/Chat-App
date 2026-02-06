package com.iti.jets.common.rmi.server;

import com.iti.jets.common.dto.model.MessageDTO;
import com.iti.jets.common.dto.model.UserDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
import com.iti.jets.common.enums.ChatType;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface IChatService extends Remote {

    BaseResponseWithListData<MessageDTO> openDirectChat(int userA, int userB) throws RemoteException;
    BaseResponse<ChatType> getChatType(int chatId) throws RemoteException;
    BaseResponse<Void> sendMessage(MessageDTO message, boolean isGroup) throws RemoteException;
    BaseResponse<Void> sendFileChunk(int chatId, UserDTO sender, String fileName, byte[] chunk, boolean isLast, boolean isGroup) throws RemoteException;
    byte[] downloadFileChunk(String filePath, long offset, int length) throws RemoteException;
}
