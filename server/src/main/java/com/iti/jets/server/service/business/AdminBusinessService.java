package com.iti.jets.server.service.business;

import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
import com.iti.jets.server.dao.admin.IAdminDAO;
import com.iti.jets.server.model.entity.UserEntity;
import com.iti.jets.server.util.ClientManager;
import com.iti.jets.server.util.ResponseFactory;

import java.rmi.RemoteException;

public class AdminBusinessService {
    private final IAdminDAO adminDao;

    private final ClientManager clientManager;

    public AdminBusinessService(IAdminDAO adminDao)
    {
        this.adminDao = adminDao;
        this.clientManager = ClientManager.getInstance();

    }

    public BaseResponse<String> broadcastMessage(String message) throws RemoteException {
        try {
            if (message == null || message.trim().isEmpty()) {
                return ResponseFactory.failureResponse("Message cannot be empty");
            }

            clientManager.broadcastMessage(message);
            return ResponseFactory.successResponse("Message broadcasted successfully",
                    "Broadcasted to " + clientManager.getConnectedClientCount() + " clients");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseFactory.failureResponse("Failed to broadcast message: " + e.getMessage());
        }
    }

    public int getConnectedClientCount() throws RemoteException {
        return clientManager.getConnectedClientCount();
    }


    public BaseResponseWithListData<UserEntity> findAllUsers() {
        try {
            return ResponseFactory.successResponseWithListData( adminDao.findAllUsers(),"Total registered users fetched successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseFactory.failureResponseWithListData("Failed to fetch total registered users: " + e.getMessage());
        }
    }


}
