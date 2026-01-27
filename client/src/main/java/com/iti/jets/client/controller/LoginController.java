package com.iti.jets.client.controller;

import com.iti.jets.client.service.LoginService;
import com.iti.jets.client.service.UpdateStatusService;
import com.iti.jets.client.util.AlertFactory;
import com.iti.jets.client.util.SessionManager;
import com.iti.jets.client.util.ViewManager;
import com.iti.jets.common.enums.UserStatus;
import com.iti.jets.common.util.ValidationUtility;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;

public class LoginController {

    private static final String INPUT_ERROR_CLASS = "input-error";

    @FXML
    private TextField phoneField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField passwordVisibleField;

    @FXML
    private Button signInButton;

    private final LoginService loginService = new LoginService();

    @FXML
    private void initialize() {
        if(SessionManager.getCurrentUser() != null){
            phoneField.setText(SessionManager.getCurrentUser().getPhoneNumber());
        }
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

        /* TODO: Add the remember me check box
        * */

        // Attempt login
        loginService.performLogin(phone, password, true);
        UpdateStatusService updateStatusService = new UpdateStatusService();
        updateStatusService.updateStatus(UserStatus.AVAILABLE);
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

        if (!ValidationUtility.isValidPhoneNumber(phone)) {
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

    @FXML
    private void handleRegister() {
        try {
            ViewManager.getInstance().showRegister();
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