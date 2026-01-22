package com.iti.jets.common.rmi.server;

import com.iti.jets.common.dto.request.AddContactRequestDTO;
import com.iti.jets.common.dto.response.AddContactResponseDTO;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.IncomingFriendRequestDTO;


import java.rmi.Remote;
import java.rmi.RemoteException;

public interface IContactService extends Remote {
    BaseResponseWithListData<AddContactResponseDTO> addContacts(AddContactRequestDTO request) throws RemoteException;

    BaseResponse<Void> acceptFriendRequest(int senderId, int receiverId) throws RemoteException;

    BaseResponse<Void> rejectFriendRequest(int senderId, int receiverId) throws RemoteException;

    BaseResponseWithListData<IncomingFriendRequestDTO> getIncomingFriendRequests(int userId) throws RemoteException;

}
