package com.iti.jets.client.service;

import com.iti.jets.client.ClientMain;
import com.iti.jets.client.network.ClientCallback;
import com.iti.jets.client.network.RmiManager;
import com.iti.jets.client.util.AlertFactory;
import com.iti.jets.client.util.SessionManager;
import com.iti.jets.client.util.ViewManager;
import com.iti.jets.common.dto.model.UserDTO;
import com.iti.jets.common.dto.request.LoginRequestDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.enums.UserStatus;

import java.rmi.RemoteException;

public class LoginService {
    /**
     * Performs the login operation via RMI
     */
    public void performLogin(String phone, String password, boolean rememberMe) {
        try {
            // Check RMI connection
            if (RmiManager.getInstance().getUserService() == null) {
                AlertFactory.showError("Connection Error: Failed to connect to server");
                return;
            }

            // Send login request
            BaseResponse<UserDTO> response = RmiManager.getInstance()
                    .getUserService()
                    .login(new LoginRequestDTO(phone, password, rememberMe));

            // Handle response
            handleLoginResponse(response, rememberMe);

        } catch (RemoteException e) {
            e.printStackTrace();
            AlertFactory.showError("Connection Error: Failed to connect to server");
        } catch (Exception e) {
            e.printStackTrace();
            AlertFactory.showError("An unexpected error occurred. Please try again.");
        }
    }

    /**
     * Handles the login response from server
     */
    public void handleLoginResponse(BaseResponse<UserDTO> response, boolean rememberMe) {
        if (response == null) {
            AlertFactory.showError("Invalid server response");
            return;
        }

        if (response.isSuccess()) {
            UserDTO user = response.getData();
            if (user != null) {

                SessionManager.setCurrentUser(user);

                // Register client callback with server
                try {
                    ClientCallback callback = ClientCallback.getInstance();
                    BaseResponse<String> callbackResponse = RmiManager.getInstance()
                            .getUserService()
                            .registerClientCallback(user.getUserId(), callback);
                    
                    if (!callbackResponse.isSuccess()) {
                        System.err.println("Warning: Failed to register client callback: " + callbackResponse.getMessage());
                    }
                } catch (Exception e) {
                    System.err.println("Error registering client callback: " + e.getMessage());
                    e.printStackTrace();
                }

                AlertFactory.showSuccess("Welcome " + user.getUserName());
                // Update the user statues
                UpdateStatusService updateStatusService = new UpdateStatusService();
                updateStatusService.updateStatus(UserStatus.AVAILABLE);

                // Switching to chat room scene
                try {
                    ViewManager.getInstance().showChat();
                } catch (Exception e) {
                    e.printStackTrace();
                    AlertFactory.showError("Error loading register page");
                }
            } else {
                AlertFactory.showError("User data not received from server");
            }
        } else {
            AlertFactory.showError(response.getMessage());
        }
    }
}
