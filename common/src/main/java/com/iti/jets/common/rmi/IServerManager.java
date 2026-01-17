package com.iti.jets.common.rmi;
import com.iti.jets.common.rmi.IClientCallback;
import java.rmi.Remote;
import java.rmi.RemoteException;

public interface IServerManager extends Remote {
    void registerClient(IClientCallback client) throws RemoteException;
}
