package com.iti.jets.server.controller;

import com.iti.jets.common.dto.model.UserDto;
import com.iti.jets.common.model.dto.request.user.UserLoginRequest;
import com.iti.jets.common.model.dto.request.user.UserRegistrationRequest;
import com.iti.jets.common.model.dto.response.BaseResponse;
import com.iti.jets.common.model.dto.response.ResponseFactory;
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
    public BaseResponse<Integer> registerUser(UserRegistrationRequest request) throws RemoteException {

        try {
            return userService.registerUserLogic(request);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseFactory.failure("Server Internal Error");        }
    }

    @Override
    public BaseResponse<UserDto> login(UserLoginRequest request) {
        try {
            return userService.login(request);
        }catch (Exception e){
            e.printStackTrace();
            return ResponseFactory.failure("Server Internal Error");
        }
    }
}
