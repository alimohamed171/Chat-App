package com.iti.jets.server.service.rmi;

import com.iti.jets.common.dto.request.AddContactRequestDTO;
import com.iti.jets.common.dto.response.*;
import com.iti.jets.common.rmi.server.IContactService;
import com.iti.jets.server.service.business.ContactBusinessService;
import com.iti.jets.server.util.ResponseFactory;

import javax.rmi.ssl.SslRMIClientSocketFactory;
import javax.rmi.ssl.SslRMIServerSocketFactory;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class ContactService extends UnicastRemoteObject implements IContactService {

    private final ContactBusinessService contactBusinessService;

    public ContactService(ContactBusinessService contactBusinessService) throws RemoteException {
        super(0,new SslRMIClientSocketFactory(),
                new SslRMIServerSocketFactory());
        this.contactBusinessService = contactBusinessService;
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
            return contactBusinessService.acceptFriendRequest(senderId, receiverId);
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
