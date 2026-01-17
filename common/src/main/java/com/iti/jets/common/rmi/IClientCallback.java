package com.iti.jets.common.rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface IClientCallback extends Remote {
    void serverStarted() throws RemoteException;
    void serverStopped() throws RemoteException;
}
