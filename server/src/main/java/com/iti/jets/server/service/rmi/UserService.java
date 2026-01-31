package com.iti.jets.server.service.rmi;

import com.iti.jets.common.dto.model.UserDTO;
import com.iti.jets.common.dto.request.*;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.LoginResponse;
import com.iti.jets.common.rmi.client.IClientCallback;
import com.iti.jets.common.rmi.server.IUserService;
import com.iti.jets.server.service.business.UserBusinessService;
import com.iti.jets.server.util.ClientManager;
import com.iti.jets.server.util.ResponseFactory;

import javax.rmi.ssl.SslRMIClientSocketFactory;
import javax.rmi.ssl.SslRMIServerSocketFactory;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class UserService extends UnicastRemoteObject implements IUserService {

    private final UserBusinessService userBusinessService;
    private final ClientManager clientManager;

    public UserService(UserBusinessService userBusinessService) throws RemoteException {
//        super(0,new SslRMIClientSocketFactory(),
//                new SslRMIServerSocketFactory());
        this.userBusinessService = userBusinessService;
        this.clientManager = ClientManager.getInstance();
    }

    @Override
    public BaseResponse<UserDTO> registerUser(RegisterRequestDTO request) throws RemoteException {

        try {
            return userBusinessService.registerUserLogic(request);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseFactory.failureResponse("Server Internal Error");
        }
    }

    @Override
    public BaseResponse<LoginResponse> login(LoginRequestDTO request) throws RemoteException {
        try {
            return userBusinessService.loginUserLogic(request);
        }catch (Exception e){
            e.printStackTrace();
            return ResponseFactory.failureResponse("Server Internal Error");
        }
    }
    @Override
    public BaseResponse<UserDTO> loginWithToken(AutoLoginRequestDTO request) throws RemoteException
    {
        try {
            return userBusinessService.loginWithTokenLogic(request);
        }catch (Exception e){
            e.printStackTrace();
            return ResponseFactory.failureResponse("Server Internal Error");
        }
    }

    @Override
    public BaseResponse<Void> updateStatus(UpdateStatusRequestDTO request) throws RemoteException {
        try{
            BaseResponse<Void> response = userBusinessService.updateStatusLogic(request);

            if (response.isSuccess()) {
                List<Integer> friendIds = userBusinessService.getFriendIds(request.getUserId());
                clientManager.notifyStatusChange(friendIds, request.getUserId(), request.getStatus());
            }
            return response;
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseFactory.failureResponse("Server Internal Error");
        }
    }

    @Override
    public BaseResponse<Void> updateUserData(UpdateUserDataRequestDTO request) throws RemoteException{
        try{
            BaseResponse<Void> response = userBusinessService.updateUserDataLogic(request);
            if (response.isSuccess()) {
                List<Integer> friendIds = userBusinessService.getFriendIds(request.getUserId());
                clientManager.notifyUserDataChanged(friendIds, request);
            }
            return response;

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseFactory.failureResponse("Server Internal Error");
        }
    }

    @Override
    public BaseResponse<UserDTO> findUserById(int userId) throws RemoteException {
        try{
            return userBusinessService.findUserByIdLogic(userId);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseFactory.failureResponse("Server Internal Error");
        }
    }

    @Override
    public BaseResponse<String> registerClientCallback(int userId, IClientCallback callback) throws RemoteException {
        try {
            if (callback == null) {
                return ResponseFactory.failureResponse("Callback cannot be null");
            }
            clientManager.registerClient(userId, callback);
            return ResponseFactory.successResponse("Client registered successfully", "Client callback registered");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseFactory.failureResponse("Failed to register client: " + e.getMessage());
        }
    }

    @Override
    public BaseResponse<String> unregisterClientCallback(int userId) throws RemoteException {
        try {
            clientManager.unregisterClient(userId);
            return ResponseFactory.successResponse("Client unregistered successfully", "Client callback unregistered");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseFactory.failureResponse("Failed to unregister client: " + e.getMessage());
        }
    }

    @Override
    public BaseResponse<Boolean> destroySession(int sessionId) throws RemoteException {
        try {
            return userBusinessService.destroySessionLogic(sessionId);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseFactory.failureResponse("Failed to Destroy Session: " + e.getMessage());
        }
    }
}
