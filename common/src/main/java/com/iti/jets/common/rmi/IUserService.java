package com.iti.jets.common.rmi;

import com.iti.jets.common.dto.model.UserDto;
import com.iti.jets.common.model.dto.request.user.UserLoginRequest;
import com.iti.jets.common.model.dto.request.user.UserRegistrationRequest;
import com.iti.jets.common.model.dto.response.BaseResponse;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface IUserService  extends Remote {
    BaseResponse<Integer> registerUser(UserRegistrationRequest request) throws RemoteException;
    BaseResponse<UserDto> login(UserLoginRequest request) throws RemoteException;
}
