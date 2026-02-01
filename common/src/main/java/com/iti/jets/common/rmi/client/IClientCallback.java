
package com.iti.jets.common.rmi.client;

import com.iti.jets.common.dto.model.GroupChatDTO;
import com.iti.jets.common.dto.model.MessageDTO;
import com.iti.jets.common.dto.request.UpdateUserDataRequestDTO;
import com.iti.jets.common.dto.response.IncomingFriendRequestDTO;
import com.iti.jets.common.enums.UserStatus;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Client callback interface for server-to-client communication
 */
public interface IClientCallback extends Remote {
    /**
     * Called by server to broadcast a message to the client
     * @param message The message to broadcast
     * @throws RemoteException if communication fails
     */
    void onBroadcastMessage(String message) throws RemoteException;

    /**
     * Called by server to notify client that server is shutting down
     * @param message The shutdown message
     * @throws RemoteException if communication fails
     */
    void onServerShutdown(String message) throws RemoteException;

    void onStatusUpdate(int userId, UserStatus newStatus) throws RemoteException;

    void onMessageReceived(MessageDTO message) throws RemoteException;

    void onUserDataUpdate(UpdateUserDataRequestDTO request) throws RemoteException;

    void onFriendAdded(int friendId) throws RemoteException;

    void onGroupCreated(GroupChatDTO group) throws RemoteException;

//    void onFriendRequestReceived(IncomingFriendRequestDTO request) throws RemoteException;
}
