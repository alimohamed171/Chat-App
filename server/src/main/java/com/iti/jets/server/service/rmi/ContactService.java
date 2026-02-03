package com.iti.jets.server.service.rmi;

import com.iti.jets.common.dto.model.NotificationDTO;
import com.iti.jets.common.dto.request.AddContactRequestDTO;
import com.iti.jets.common.dto.request.CreateNewCategoryDTO;
import com.iti.jets.common.dto.response.*;
import com.iti.jets.common.enums.AddContactStatus;
import com.iti.jets.common.rmi.server.IContactService;
import com.iti.jets.server.service.business.ContactBusinessService;
import com.iti.jets.server.service.business.NotificationBusinessService;
import com.iti.jets.server.util.ClientManager;
import com.iti.jets.server.util.ResponseFactory;

import javax.rmi.ssl.SslRMIClientSocketFactory;
import javax.rmi.ssl.SslRMIServerSocketFactory;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class ContactService extends UnicastRemoteObject implements IContactService {

    private final ContactBusinessService contactBusinessService;
    private final NotificationBusinessService notificationBusinessService;
    private final ClientManager clientManager;

    public ContactService(ContactBusinessService contactBusinessService, NotificationBusinessService notificationBusinessService) throws RemoteException {
//        super(0,new SslRMIClientSocketFactory(),
//                new SslRMIServerSocketFactory());
        this.contactBusinessService = contactBusinessService;
        this.notificationBusinessService = notificationBusinessService;
        this.clientManager = ClientManager.getInstance();
    }

    @Override
    public BaseResponseWithListData<AddContactResponseDTO> addContacts(AddContactRequestDTO request) throws RemoteException {
        try {
            BaseResponseWithListData<AddContactResponseDTO> results = contactBusinessService.addContacts(request);

            // Notify users if friend request accepted by default on previous pending requests
            if (results.isSuccess()) {
                for (var res : results.getData()) {
                    if (res.getStatus() == AddContactStatus.REQUEST_ACCEPTED) {
                        int receiverId = contactBusinessService.getUserIdByPhone(res.getPhoneNumber());
                        if (receiverId != -1) {
                            contactBusinessService.sendAcceptFriendNotification(request.getOwnerId(), receiverId, notificationBusinessService);
                            clientManager.notifyOnAcceptedRequest(request.getOwnerId(), receiverId);
                        }
                    }
                    if (res.getStatus() == AddContactStatus.REQUEST_SENT) {
                        int receiverId = contactBusinessService.getUserIdByPhone(res.getPhoneNumber());
                        if (receiverId != -1) {
                            contactBusinessService.sendFriendRequestNotification(request.getOwnerId(), receiverId, notificationBusinessService);
                            clientManager.notifyFriendRequestReceived(receiverId);
                        }
                    }
                }
            }
            return results;
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseFactory.failureResponseWithListData("Server Internal Error");
        }
    }

    @Override
    public BaseResponse<Void> acceptFriendRequest(int senderId, int receiverId) throws RemoteException {
        try {
            BaseResponse<Void> res = contactBusinessService.acceptFriendRequest(senderId, receiverId);
            if (res.isSuccess()) {
                contactBusinessService.sendAcceptFriendNotification(senderId, receiverId, notificationBusinessService);
                clientManager.notifyOnAcceptedRequest(senderId, receiverId);
            }
            return res;

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseFactory.failureResponse(
                    "Server internal error"
            );
        }
    }


    @Override
    public BaseResponse<Void> rejectFriendRequest(int senderId, int receiverId) throws RemoteException {
        try {
            BaseResponse<Void> res = contactBusinessService.rejectRequest(senderId, receiverId);
            if (res.isSuccess()) {
                contactBusinessService.sendRejectFriendNotification(senderId, receiverId, notificationBusinessService);
                clientManager.notifyFriendRequestRejected(senderId);
            }
            return res;
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseFactory.failureResponse("Server internal error");
        }
    }

    @Override
    public BaseResponseWithListData<IncomingFriendRequestDTO> getIncomingFriendRequests(int userId) throws RemoteException {
        try {
            return contactBusinessService.getIncomingFriendRequests(userId);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseFactory.failureResponseWithListData("Server internal error");
        }
    }

    @Override
    public BaseResponseWithListData<ChatContactDTO> getContactList(int ownerId) throws RemoteException {

        try {
            return contactBusinessService.getContactList(ownerId);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseFactory.failureResponseWithListData("Server internal error");
        }
    }

    @Override
    public BaseResponse<Void> createCategory(CreateNewCategoryDTO request) throws RemoteException {
        try {
            return contactBusinessService.createCategory(request);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseFactory.failureResponse("Server internal error");
        }
    }
}
