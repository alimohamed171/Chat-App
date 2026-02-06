package com.iti.jets.client.util.helper;

import com.iti.jets.client.network.RmiManager;
import com.iti.jets.common.dto.model.UserDTO;

/**
 * Utility class for client cleanup operations
 */
public class ClientCleanup {
    
    /**
     * Unregisters the client callback from the server
     */
    public static void unregisterClient() {
        try {
            UserDTO currentUser = SessionManager.getCurrentUser();
            if (currentUser != null && RmiManager.getInstance().getUserService() != null) {
                RmiManager.getInstance()
                        .getUserService()
                        .unregisterClientCallback(currentUser.getUserId());
            }
        } catch (Exception e) {
            System.err.println("Error unregistering client: " + e.getMessage());
        }
    }
}


