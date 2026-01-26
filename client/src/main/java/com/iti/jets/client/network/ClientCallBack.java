package com.iti.jets.client.network;

import com.iti.jets.client.controller.ChatController;
import com.iti.jets.common.enums.UserStatus;
import com.iti.jets.common.rmi.client.IClientCallBack;
import javafx.application.Platform;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class ClientCallBack extends UnicastRemoteObject implements IClientCallBack {


    private final ChatController chatController;

    public ClientCallBack(ChatController chatController) throws RemoteException {
        this.chatController = chatController;
    }

    @Override
    public void notifyOnStatusChange(int userId, UserStatus newStatus) {
        // RMI thread → MUST switch to JavaFX thread
        Platform.runLater(() ->
                chatController.updateUserStatusUI(userId, newStatus)
        );
    }
}
