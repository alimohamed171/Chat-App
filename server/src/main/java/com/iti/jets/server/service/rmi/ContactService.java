package com.iti.jets.server.service.rmi;

import com.iti.jets.common.dto.request.AddContactRequestDTO;
import com.iti.jets.common.dto.response.*;
import com.iti.jets.common.rmi.server.IContactService;
import com.iti.jets.server.service.business.ContactBusinessService;
import com.iti.jets.server.util.ClientManager;
import com.iti.jets.server.util.ResponseFactory;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class ContactService extends UnicastRemoteObject implements IContactService {

    private final ContactBusinessService contactBusinessService;
    private final ClientManager clientManager;

    public ContactService(ContactBusinessService contactBusinessService) throws RemoteException {
        this.contactBusinessService = contactBusinessService;
        this.clientManager = ClientManager.getInstance();
    }

    @Override
    public BaseResponseWithListData<AddContactResponseDTO> addContacts(AddContactRequestDTO request) throws RemoteException {
        try {
            return contactBusinessService.addContacts(request);
        }catch (Exception e){
            e.printStackTrace();
            return ResponseFactory.failureResponseWithListData("Server Internal Error");
        }
    }

    @Override
    public BaseResponse<Void> acceptFriendRequest(int senderId, int receiverId) throws RemoteException {
        try {
            BaseResponse<Void> res = contactBusinessService.acceptFriendRequest(senderId, receiverId);
            if(res.isSuccess()){
                clientManager.notifyOnAcceptedRequest(senderId, receiverId);
            }
            return res;
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseFactory.failureResponse("Server internal error");
        }
    }
    @Override
    public BaseResponse<Void> rejectFriendRequest(int senderId, int receiverId) throws RemoteException {
        try {
            return contactBusinessService.rejectRequest(senderId, receiverId);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseFactory.failureResponse("Server internal error");
        }
    }

    @Override
    public BaseResponseWithListData<IncomingFriendRequestDTO> getIncomingFriendRequests(int userId) throws RemoteException {
        try{
            return contactBusinessService.getIncomingFriendRequests(userId);
        }catch (Exception e) {
            e.printStackTrace();
            return ResponseFactory.failureResponseWithListData("Server internal error");
        }
    }

    @Override
    public BaseResponseWithListData<ChatContactDTO> getContactList(int ownerId) throws RemoteException {

        try {
            return contactBusinessService.getContactList(ownerId);
        }catch (Exception e){
            e.printStackTrace();
            return ResponseFactory.failureResponseWithListData("Server internal error");
        }
    }
}
