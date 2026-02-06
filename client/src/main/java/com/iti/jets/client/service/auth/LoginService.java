package com.iti.jets.client.service.auth;

import com.iti.jets.client.network.ClientCallback;
import com.iti.jets.client.network.RmiManager;
import com.iti.jets.client.service.profile.UpdateStatusService;
import com.iti.jets.client.util.helper.AlertFactory;
import com.iti.jets.client.util.helper.GlobalPreferences;
import com.iti.jets.client.util.helper.SessionManager;
import com.iti.jets.client.util.helper.ViewManager;
import com.iti.jets.common.dto.model.UserDTO;
import com.iti.jets.common.dto.request.AutoLoginRequestDTO;
import com.iti.jets.common.dto.request.LoginRequestDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.LoginResponse;
import com.iti.jets.common.enums.UserStatus;
import java.rmi.RemoteException;

import static com.iti.jets.client.util.helper.MACAddressUtil.getMacAddress;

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
            String macAddress = getMacAddress();
            // Send login request
            BaseResponse<LoginResponse> response = RmiManager.getInstance()
                    .getUserService()
                    .login(new LoginRequestDTO(phone, password, rememberMe, rememberMe? macAddress : null));
            if (response == null) {
                AlertFactory.showError("Invalid server response");
                return;
            }
            if(!response.isSuccess())
            {
                AlertFactory.showError(response.getMessage());
                return;
            }
            GlobalPreferences.clearSession();
            GlobalPreferences.clearName();
            // Handle response
            handleLoginResponse(response.getData().getUser(), rememberMe, response.getData().getSessionId(), macAddress);

        } catch (RemoteException e) {
            e.printStackTrace();
            AlertFactory.showError("Connection Error: Failed to connect to server");
        } catch (Exception e) {
            e.printStackTrace();
            AlertFactory.showError("An unexpected error occurred. Please try again.");
        }
    }
    public boolean performLoginWithToken(int sessionId, String macAddress) {
        try {
            // Check RMI connection
            if (RmiManager.getInstance().getUserService() == null) {
                AlertFactory.showError("Connection Error: Failed to connect to server");
                return false;
            }
            // Send login request
            BaseResponse<UserDTO> response = RmiManager.getInstance()
                    .getUserService()
                    .loginWithToken(new AutoLoginRequestDTO(sessionId, macAddress));

            if (response == null) {
                AlertFactory.showError("Invalid server response");
                return false;
            }
            if(!response.isSuccess())
            {
                AlertFactory.showError(response.getMessage());
                return false;
            }
            // Handle response
            return handleLoginResponse(response.getData(), false, null, null);

        } catch (RemoteException e) {
            e.printStackTrace();
            AlertFactory.showError("Connection Error: Failed to connect to server");
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            AlertFactory.showError("An unexpected error occurred. Please try again.");
            return false;
        }
    }

    /**
     * Handles the login response from server
     */
    public boolean handleLoginResponse(UserDTO user, boolean rememberMe, String sessionId, String macAddress) {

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
                return false;
            }
            if(rememberMe && sessionId != null && !sessionId.isEmpty() && macAddress != null && !macAddress.isEmpty())
            {
                GlobalPreferences.saveSession(sessionId);
                GlobalPreferences.saveName(user.getUserName());
            }
            // Update the user statues
            UpdateStatusService updateStatusService = new UpdateStatusService();
            updateStatusService.updateStatus(UserStatus.AVAILABLE);

            // Switching to chat room scene
            try {
                ViewManager.getInstance().showChat();
            } catch (Exception e) {
                e.printStackTrace();
                AlertFactory.showError("Error loading register page");
                return false;
            }
        } else {
            AlertFactory.showError("User data not received from server");
            return false;
        }
        return true;

    }
}
