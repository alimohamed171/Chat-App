package com.iti.jets.server.service.rmi;

import com.iti.jets.common.dto.model.UserDTO;
import com.iti.jets.common.dto.request.LoginRequestDTO;
import com.iti.jets.common.dto.request.RegisterRequestDTO;
import com.iti.jets.common.dto.request.UpdateStatusRequestDTO;
import com.iti.jets.common.dto.request.UpdateUserDataRequestDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.enums.UserStatus;
import com.iti.jets.common.rmi.server.IUserService;
import com.iti.jets.server.service.business.UserBusinessService;
import com.iti.jets.server.util.ResponseFactory;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class UserService extends UnicastRemoteObject implements IUserService {

    private final UserBusinessService userBusinessService;

    public UserService(UserBusinessService userBusinessService) throws RemoteException {
        this.userBusinessService = userBusinessService;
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
    public BaseResponse<UserDTO> login(LoginRequestDTO request) throws RemoteException {
        try {
            return userBusinessService.loginUserLogic(request);
        }catch (Exception e){
            e.printStackTrace();
            return ResponseFactory.failureResponse("Server Internal Error");
        }
    }

    @Override
    public BaseResponse<Void> updateStatus(UpdateStatusRequestDTO request) throws RemoteException {
        try{
            return userBusinessService.updateStatusLogic(request);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseFactory.failureResponse("Server Internal Error");
        }
    }

    @Override
    public BaseResponse<Void> updateUserData(UpdateUserDataRequestDTO request) throws RemoteException{
        try{
            return userBusinessService.updateUserDataLogic(request);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseFactory.failureResponse("Server Internal Error");
        }
    }
}
