package com.iti.jets.client.presentation.controllers;


import com.iti.jets.client.ClientMain;
import com.iti.jets.client.network.RmiManager;
import com.iti.jets.common.model.dto.response.BaseResponse;
import com.iti.jets.common.model.dto.request.user.UserLoginRequest;
import com.iti.jets.common.model.entity.User;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.rmi.RemoteException;

public class LoginController {

    @FXML
    private TextField phoneField;

    @FXML
    private PasswordField passwordField;
    @FXML
    private TextField passwordVisibleField;

    @FXML
    private Label errorLabel;

    @FXML
    private Button signInButton;

    @FXML
    private void initialize() {
        passwordVisibleField.managedProperty().bind(passwordVisibleField.visibleProperty());
        passwordField.managedProperty().bind(passwordField.visibleProperty());

        passwordVisibleField.textProperty().bindBidirectional(passwordField.textProperty());

        errorLabel.setVisible(false);

        signInButton.disableProperty().bind(
                phoneField.textProperty().isEmpty()
                        .or(passwordField.textProperty().isEmpty())
        );
    }

    @FXML
    private void handleLogin() {

        clearErrors();

        String phone = phoneField.getText().trim();
        String password = passwordField.getText();

        boolean valid = true;

        if (phone.isEmpty()) {
            phoneField.getStyleClass().add("input-error");
            errorLabel.setText("Phone number is required");
            valid = false;
        }

        else if (!phone.matches("\\+?[0-9]{10,15}")) {
            phoneField.getStyleClass().add("input-error");
            errorLabel.setText("Invalid phone number");
            valid = false;
        }

        if (password.isEmpty()) {
            passwordField.getStyleClass().add("input-error");
            passwordVisibleField.getStyleClass().add("input-error");
            errorLabel.setText("Password is required");
            valid = false;
        }

        if (!valid) {
            errorLabel.setVisible(true);
        }
        try {
            BaseResponse<User> response =
                    RmiManager.getInstance().getUserService().login(new UserLoginRequest(phone,password));
            System.out.println(response);


            if (response.isSuccess()) {
//                showAlert(Alert.AlertType.INFORMATION, "Success", response.getMessage());
                System.out.println(response.getData());
            } else {
//                showAlert(Alert.AlertType.ERROR, "Registration Failed", response.getMessage());
            }

        } catch (RemoteException e) {
            e.printStackTrace();
//            showAlert(Alert.AlertType.ERROR, "Connection Error", "Could not reach server.");
        }

    }


    @FXML
    private void handleRegister() {
        try {
            ClientMain.showRegister();
        } catch (Exception e) {
            errorLabel.setText("Error loading register page");
            errorLabel.setVisible(true);
        }
    }

    private void clearErrors() {
        errorLabel.setVisible(false);
        phoneField.getStyleClass().remove("input-error");
        passwordField.getStyleClass().remove("input-error");
        passwordVisibleField.getStyleClass().remove("input-error");
    }

    @FXML
    private void togglePasswordVisibility() {
        boolean show = passwordVisibleField.isVisible();
        passwordVisibleField.setVisible(!show);
        passwordField.setVisible(show);
    }
}