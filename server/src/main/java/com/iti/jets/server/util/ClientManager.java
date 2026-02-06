package com.iti.jets.server.util;

import com.iti.jets.common.dto.model.GroupChatDTO;
import com.iti.jets.common.dto.model.MessageDTO;
import com.iti.jets.common.dto.request.UpdateUserDataRequestDTO;
import com.iti.jets.common.enums.UserStatus;
import com.iti.jets.common.rmi.client.IClientCallback;

import java.rmi.RemoteException;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Manages connected clients and their callbacks
 */
public class ClientManager {
    private static final ClientManager instance = new ClientManager();
    private final ConcurrentHashMap<Integer, IClientCallback> clientCallbacks;
    private final CopyOnWriteArrayList<IClientCallback> allCallbacks;

    private ClientManager() {
        this.clientCallbacks = new ConcurrentHashMap<>();
        this.allCallbacks = new CopyOnWriteArrayList<>();
    }

    public static ClientManager getInstance() {
        return instance;
    }

    /**
     * Registers a client callback
     * @param userId The user ID
     * @param callback The client callback
     */
    public void registerClient(int userId, IClientCallback callback) {
        clientCallbacks.put(userId, callback);
        allCallbacks.add(callback);
        System.out.println("Client registered: User ID " + userId + " | Total clients: " + allCallbacks.size());
    }

    /**
     * Unregisters a client callback
     * @param userId The user ID
     */
    public void unregisterClient(int userId) {
        IClientCallback callback = clientCallbacks.remove(userId);
        if (callback != null) {
            allCallbacks.remove(callback);
            System.out.println("Client unregistered: User ID " + userId + " | Total clients: " + allCallbacks.size());
        }
    }

    /**
     * Broadcasts a message to all connected clients
     * @param message The message to broadcast
     */
    public void broadcastMessage(String message) {
        System.out.println("Broadcasting message to " + allCallbacks.size() + " clients: " + message);
        allCallbacks.removeIf(callback -> {
            try {
                callback.onBroadcastMessage(message);
                return false; // Keep the callback
            } catch (RemoteException e) {
                System.err.println("Failed to send broadcast to client, removing: " + e.getMessage());
                return true; // Remove the callback
            }
        });
    }

    /**
     * Notifies all clients that the server is shutting down
     * @param message The shutdown message
     */
    public void notifyServerShutdown(String message) {
        System.out.println("Notifying " + allCallbacks.size() + " clients about server shutdown");
        allCallbacks.forEach(callback -> {
            try {
                callback.onServerShutdown(message);
            } catch (RemoteException e) {
                System.err.println("Failed to notify client about shutdown: " + e.getMessage());
            }
        });
        // Clear all callbacks after notification
        clientCallbacks.clear();
        allCallbacks.clear();
    }

    /**
     * Gets the number of connected clients
     * @return The number of connected clients
     */
    public int getConnectedClientCount() {
        return allCallbacks.size();
    }

    /**
     * Clears all registered clients
     */
    public void clearAll() {
        clientCallbacks.clear();
        allCallbacks.clear();
    }

    public void notifyStatusChange(List<Integer> friendIds, int updaterId, UserStatus newStatus) {
        for (Integer friendId : friendIds) {
            IClientCallback callback = clientCallbacks.get(friendId);

            if (callback != null) {
                try {
                    callback.onStatusUpdate(updaterId, newStatus);
                } catch (RemoteException e) {
                    unregisterClient(friendId);
                }
            }
        }
    }

    public void notifyUserDataChanged(List<Integer> friendIds, UpdateUserDataRequestDTO request){
        for (Integer friendId : friendIds) {
            IClientCallback callback = clientCallbacks.get(friendId);

            if (callback != null) {
                try {
                    callback.onUserDataUpdate(request);
                } catch (RemoteException e) {
                    unregisterClient(friendId);
                }
            }
        }
    }

    /**
     * Notify single user that a message was received
     * */
    public void notifyMessageReceived(int receiverId, MessageDTO message){
        IClientCallback callback = clientCallbacks.get(receiverId);

        if(callback != null){
            try {
                callback.onMessageReceived(message);
            } catch (RemoteException e) {
                unregisterClient(receiverId);
            }
        }
    }

    public void notifyOnAcceptedRequest(int senderId, int receiverId){
        IClientCallback senderCallback = clientCallbacks.get(senderId);
        IClientCallback receiverCallback = clientCallbacks.get(receiverId);

        if(senderCallback != null){
            try {
                senderCallback.onFriendAdded(receiverId);
            } catch (RemoteException e) {
                unregisterClient(senderId);
            }
        }

        if(receiverCallback != null){
            try {
                receiverCallback.onFriendAdded(senderId);
            } catch (RemoteException e) {
                unregisterClient(receiverId);
            }
        }
    }

    public void notifyNewGroupMembers(GroupChatDTO group, List<Integer> memberIds) {

        for (Integer memberId : memberIds) {
            IClientCallback callback = clientCallbacks.get(memberId);

            if (callback != null) {
                try {
                    callback.onGroupCreated(group);
                } catch (RemoteException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public void notifyFriendRequestReceived(int userId){
        IClientCallback callback = clientCallbacks.get(userId);

        if (callback != null) {
            try {
                callback.onFriendRequestReceived();
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
    }

    public void notifyFriendRequestRejected(int userId){
        IClientCallback callback = clientCallbacks.get(userId);

        if (callback != null) {
            try {
                callback.onFriendRequestRejected();
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
    }
}


