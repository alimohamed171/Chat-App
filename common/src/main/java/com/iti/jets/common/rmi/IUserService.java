package com.iti.jets.common.rmi;

import com.iti.jets.common.model.dto.BaseResponse;
import com.iti.jets.common.model.dto.UserRegistrationRequest;
import com.iti.jets.common.model.dto.UserRegistrationResponse;
import com.iti.jets.common.model.dto.user.UserLoginRequest;
import com.iti.jets.common.model.entity.User;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface IUserService  extends Remote {
    UserRegistrationResponse registerUser(UserRegistrationRequest request) throws RemoteException;
    BaseResponse<User> login(UserLoginRequest request) throws RemoteException;
}
