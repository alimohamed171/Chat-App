package com.iti.jets.server.controller;

import com.iti.jets.common.rmi.IClientCallback;
import java.rmi.server.UnicastRemoteObject;

public class ClientCallback extends UnicastRemoteObject implements IClientCallback {

    protected ClientCallback() throws Exception {
        super();
    }

    @Override
    public void serverStarted() {
        System.out.println("Server has started!");
    }

    @Override
    public void serverStopped() {
        System.out.println("Server has stopped!");
    }
}
