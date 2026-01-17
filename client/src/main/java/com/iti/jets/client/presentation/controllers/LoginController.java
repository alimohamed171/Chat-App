package com.iti.jets.client.presentation.controllers;

import com.iti.jets.client.ClientMain;
import com.iti.jets.client.network.RmiManager;
import com.iti.jets.client.util.AlertFactory;
import com.iti.jets.client.util.UserSession;
import com.iti.jets.common.model.dto.response.BaseResponse;
import com.iti.jets.common.model.dto.request.user.UserLoginRequest;
import com.iti.jets.common.model.dto.response.LoginResponseDto;
import com.iti.jets.common.model.entity.User;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.rmi.RemoteException;

public class LoginController {

    private static final String PHONE_REGEX = "\\+?[0-9]{10,15}";
    private static final String INPUT_ERROR_CLASS = "input-error";

    @FXML
    private TextField phoneField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField passwordVisibleField;

    @FXML
    private Button signInButton;

    @FXML
    private void initialize() {
        setupPasswordVisibilityBinding();
        setupSignInButtonBinding();
    }

    /**
     * Sets up bidirectional binding between password field and visible password field
     */
    private void setupPasswordVisibilityBinding() {
        passwordVisibleField.managedProperty().bind(passwordVisibleField.visibleProperty());
        passwordField.managedProperty().bind(passwordField.visibleProperty());
        passwordVisibleField.textProperty().bindBidirectional(passwordField.textProperty());
    }

    /**
     * Disables sign-in button when phone or password is empty
     */
    private void setupSignInButtonBinding() {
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

        // Validate inputs
        if (!validateInputs(phone, password)) {
            return;
        }
        // Attempt login
        performLogin(phone, password);
    }

    /**
     * Validates phone and password inputs
     *
     * @return true if all inputs are valid, false otherwise
     */
    private boolean validateInputs(String phone, String password) {
        if (phone.isEmpty()) {
            markFieldAsError(phoneField);
            AlertFactory.showError("Phone number is required");
            return false;
        }

        if (!phone.matches(PHONE_REGEX)) {
            markFieldAsError(phoneField);
            AlertFactory.showError("Invalid phone number format");
            return false;
        }

        if (password.isEmpty()) {
            markFieldAsError(passwordField);
            markFieldAsError(passwordVisibleField);
            AlertFactory.showError("Password is required");
            return false;
        }

        return true;
    }

    /**
     * Performs the login operation via RMI
     */
    private void performLogin(String phone, String password) {
        try {
            // Check RMI connection
            if (RmiManager.getInstance().getUserService() == null) {
                AlertFactory.showError("Connection Error: Failed to connect to server");
                return;
            }

            // Send login request
            BaseResponse<LoginResponseDto> response = RmiManager.getInstance()
                    .getUserService()
                    .login(new UserLoginRequest(phone, password));

            // Handle response
            handleLoginResponse(response);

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
    private void handleLoginResponse(BaseResponse<LoginResponseDto> response) {
        if (response == null) {
            AlertFactory.showError("Invalid server response");
            return;
        }

        if (response.isSuccess()) {
            LoginResponseDto payload = response.getData();
            User user = payload.getUser();
            if (user != null) {

                UserSession.setCurrentUser(user);

                UserSession.setFriends(payload.getFriends());
                AlertFactory.showSuccess("Welcome " + user.getUserName());
                // Switching to chat room scene
                try {
                    ClientMain.showChat();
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

    @FXML
    private void handleRegister() {
        try {
            ClientMain.showRegister();
        } catch (Exception e) {
            e.printStackTrace();
            AlertFactory.showError("Error loading register page");
        }
    }

    /**
     * Clears error styling from input fields
     */
    private void clearErrors() {
        phoneField.getStyleClass().remove(INPUT_ERROR_CLASS);
        passwordField.getStyleClass().remove(INPUT_ERROR_CLASS);
        passwordVisibleField.getStyleClass().remove(INPUT_ERROR_CLASS);
    }

    /**
     * Marks a field as having an error
     */
    private void markFieldAsError(TextInputControl field) {
        if (!field.getStyleClass().contains(INPUT_ERROR_CLASS)) {
            field.getStyleClass().add(INPUT_ERROR_CLASS);
        }
    }

    @FXML
    private void togglePasswordVisibility() {
        boolean isPasswordFieldVisible = passwordField.isVisible();
        passwordField.setVisible(!isPasswordFieldVisible);
        passwordVisibleField.setVisible(isPasswordFieldVisible);
    }
}