package com.iti.jets.common.rmi.server;

import com.iti.jets.common.dto.request.AddContactRequestDTO;
import com.iti.jets.common.dto.request.CreateNewCategoryDTO;
import com.iti.jets.common.dto.response.*;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface IContactService extends Remote {
    BaseResponseWithListData<AddContactResponseDTO> addContacts(AddContactRequestDTO request) throws RemoteException;

    BaseResponse<Void> acceptFriendRequest(int senderId, int receiverId) throws RemoteException;

    BaseResponse<Void> rejectFriendRequest(int senderId, int receiverId) throws RemoteException;

    BaseResponseWithListData<IncomingFriendRequestDTO> getIncomingFriendRequests(int userId) throws RemoteException;

    BaseResponseWithListData<ChatContactDTO> getContactList(int ownerId) throws RemoteException;

    BaseResponse<Void> createCategory(CreateNewCategoryDTO request) throws RemoteException;
}
