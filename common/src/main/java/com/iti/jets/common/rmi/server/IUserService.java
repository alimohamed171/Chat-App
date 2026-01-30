package com.iti.jets.common.rmi.server;

import com.iti.jets.common.dto.model.UserDTO;
import com.iti.jets.common.dto.request.*;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.LoginResponse;
import com.iti.jets.common.rmi.client.IClientCallback;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface IUserService extends Remote {
    BaseResponse<UserDTO> registerUser(RegisterRequestDTO request) throws RemoteException;
    BaseResponse<LoginResponse> login(LoginRequestDTO request) throws RemoteException;
    BaseResponse<UserDTO> loginWithToken(AutoLoginRequestDTO request) throws RemoteException;
    BaseResponse<Void> updateStatus(UpdateStatusRequestDTO request) throws RemoteException;
    BaseResponse<Void> updateUserData(UpdateUserDataRequestDTO request) throws RemoteException;
    BaseResponse<UserDTO> findUserById(int userId) throws RemoteException;
    BaseResponse<String> registerClientCallback(int userId, IClientCallback callback) throws RemoteException;
    BaseResponse<String> unregisterClientCallback(int userId) throws RemoteException;
    BaseResponse<Boolean> destroySession(int sessionId) throws RemoteException;
}
