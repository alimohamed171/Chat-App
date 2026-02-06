package com.iti.jets.client.util.helper;

import com.iti.jets.client.network.RmiManager;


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
