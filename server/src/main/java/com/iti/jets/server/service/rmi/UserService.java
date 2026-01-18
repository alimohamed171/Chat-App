package com.iti.jets.server.service.rmi;

import com.iti.jets.common.dto.model.UserDTO;
import com.iti.jets.common.dto.request.LoginRequestDTO;
import com.iti.jets.common.dto.request.RegisterRequestDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.rmi.IUserService;
import com.iti.jets.server.service.business.UserBusinessService;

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
            return new BaseResponse<>(false, "Server Internal Error");
        }
    }

    @Override
    public BaseResponse<UserDTO> login(LoginRequestDTO request) {
        try {
            return userBusinessService.login(request);
        }catch (Exception e){
            e.printStackTrace();
            return new BaseResponse<>(false, "Server Internal Error");
        }
    }
}
