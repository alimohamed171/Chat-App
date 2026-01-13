package com.iti.jets.common.rmi;

import com.iti.jets.common.model.dto.response.BaseResponse;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface IChatService extends Remote {
    BaseResponse<Integer> registerUser() throws RemoteException;

}
