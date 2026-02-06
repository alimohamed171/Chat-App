package com.iti.jets.client.service.auth;

import com.iti.jets.client.network.RmiManager;
import com.iti.jets.client.util.helper.AlertFactory;
import com.iti.jets.client.util.helper.ViewManager;
import com.iti.jets.common.dto.model.UserDTO;
import com.iti.jets.common.dto.request.RegisterRequestDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import javafx.scene.control.Alert;

import java.rmi.RemoteException;

public class RegisterService {

    public void performRegister(RegisterRequestDTO request) {

        try {
            BaseResponse<UserDTO> response =
                    RmiManager.getInstance()
                            .getUserService()
                            .registerUser(request);

            if (response.isSuccess()) {
                AlertFactory.showAlert(Alert.AlertType.INFORMATION, "Success", response.getMessage());

                // Switching to log in scene
                try {
                    ViewManager.getInstance().showLogin();
                } catch (Exception e) {
                    e.printStackTrace();
                    AlertFactory.showError("Error loading login page");
                }

            } else {
                AlertFactory.showError(response.getMessage());
            }

        } catch (RemoteException e) {
            System.out.println(e.getMessage());
            AlertFactory.showError("Could not reach server");
        }
    }
}
