package com.iti.jets.common.rmi.client;

import com.iti.jets.common.enums.UserStatus;

import java.rmi.RemoteException;

public interface IClientCallBack {
    void notifyOnStatusChange(int userId, UserStatus newStatus) throws RemoteException;
}
