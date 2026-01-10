package com.iti.jets.server.controller;

import com.iti.jets.common.model.dto.BaseResponse;
import com.iti.jets.common.model.dto.ResponseFactory;
import com.iti.jets.common.model.dto.UserRegistrationRequest;
import com.iti.jets.common.model.dto.UserRegistrationResponse;
import com.iti.jets.common.model.dto.user.UserLoginRequest;
import com.iti.jets.common.model.entity.User;
import com.iti.jets.common.rmi.IUserService;
import com.iti.jets.server.service.UserService;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class UserController extends UnicastRemoteObject implements IUserService {

    private final UserService userService;

    public UserController(UserService userService) throws RemoteException {
        this.userService = userService;
    }

    @Override
    public UserRegistrationResponse registerUser(UserRegistrationRequest request) throws RemoteException {

        try {
            return userService.registerUserLogic(request);
        } catch (Exception e) {
            e.printStackTrace();
            return new UserRegistrationResponse(false, "Server Internal Error", -1);
        }
    }

    @Override
    public BaseResponse<User> login(UserLoginRequest request) throws RemoteException {
        try {
            return userService.login(request);
        }catch (Exception e){
            e.printStackTrace();
            return ResponseFactory.failure("Server Internal Error");
        }
    }
}
