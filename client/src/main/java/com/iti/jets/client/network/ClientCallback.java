package com.iti.jets.client.network;

import com.iti.jets.common.rmi.IClientCallback;
import java.rmi.server.UnicastRemoteObject;
import java.rmi.RemoteException;

public class ClientCallback extends UnicastRemoteObject implements IClientCallback {

    protected ClientCallback() throws RemoteException {
        super();
    }

    @Override
    public void serverStarted() {
        System.out.println(">>> Server started!");
        // You can update UI here
    }

    @Override
    public void serverStopped() {
        System.out.println(">>> Server stopped!");
        // You can update UI here
    }
}
