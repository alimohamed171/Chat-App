package com.iti.jets.client.service.contact;

import com.iti.jets.client.network.RmiManager;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
import com.iti.jets.common.dto.response.ChatContactDTO;
import com.iti.jets.common.dto.response.IncomingFriendRequestDTO;
import com.iti.jets.common.rmi.server.IContactService;

import java.rmi.RemoteException;

public class ContactClientService {

    private final IContactService contactService;

    public ContactClientService() {
        this.contactService = RmiManager.getInstance().getContactService();
    }

    public BaseResponseWithListData<IncomingFriendRequestDTO> getIncomingFriendRequests(int userId) throws RemoteException {
        return contactService.getIncomingFriendRequests(userId);
    }

    public BaseResponse<Void> acceptFriendRequest(int senderId, int receiverId) throws RemoteException {
        return contactService.acceptFriendRequest(senderId, receiverId);
    }

    public BaseResponse<Void> rejectFriendRequest(int senderId, int receiverId) throws RemoteException {
        return contactService.rejectFriendRequest(senderId, receiverId);
    }

    public BaseResponseWithListData<ChatContactDTO> getContactList(int ownerId) throws RemoteException {
        return contactService.getContactList(ownerId);
    }
}
