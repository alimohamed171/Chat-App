package com.iti.jets.common.rmi.server;

import com.iti.jets.common.dto.model.UserDTO;
import com.iti.jets.common.dto.request.LoginRequestDTO;
import com.iti.jets.common.dto.request.RegisterRequestDTO;
import com.iti.jets.common.dto.request.UpdateStatusRequestDTO;
import com.iti.jets.common.dto.request.UpdateUserDataRequestDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.enums.UserStatus;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface IUserService extends Remote {
    BaseResponse<UserDTO> registerUser(RegisterRequestDTO request) throws RemoteException;
    BaseResponse<UserDTO> login(LoginRequestDTO request) throws RemoteException;
    BaseResponse<Void> updateStatus(UpdateStatusRequestDTO request) throws RemoteException;
    BaseResponse<Void> updateUserData(UpdateUserDataRequestDTO request) throws RemoteException;
}
