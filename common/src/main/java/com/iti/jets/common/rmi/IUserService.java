package com.iti.jets.common.rmi;

import com.iti.jets.common.model.dto.contacts.AddContactsRequest;
import com.iti.jets.common.model.dto.response.BaseResponse;
import com.iti.jets.common.model.dto.request.user.UserRegistrationRequest;
import com.iti.jets.common.model.dto.request.user.UserLoginRequest;
import com.iti.jets.common.model.dto.response.LoginResponseDto;
import com.iti.jets.common.model.entity.User;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface IUserService  extends Remote {
    BaseResponse<Integer> registerUser(UserRegistrationRequest request) throws RemoteException;
    BaseResponse<LoginResponseDto> login(UserLoginRequest request) throws RemoteException;
}
