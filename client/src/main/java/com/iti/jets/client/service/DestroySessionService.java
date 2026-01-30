package com.iti.jets.client.service;

import com.iti.jets.client.network.RmiManager;
import com.iti.jets.client.util.AlertFactory;


public class DestroySessionService {
    public static void destroySession(int sessionId)
    {
        try{
            if (RmiManager.getInstance().getUserService() == null) {
                AlertFactory.showError("Connection Error: Failed to connect to server");
                return;
            }
            RmiManager.getInstance().getUserService().destroySession(sessionId);
        }catch(Exception e)
        {
            e.printStackTrace();
            AlertFactory.showError("An unexpected error occurred. Please try again.");
        }
    }
}
