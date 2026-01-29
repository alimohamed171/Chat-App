package com.iti.jets.server.controller;

import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.server.model.dtos.AdminDTO;
import com.iti.jets.server.service.business.AdminBusinessService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class PasswordResetController {

    @FXML
    private PasswordField newPasswordField;

    @FXML
    private TextField newPasswordVisibleField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private TextField confirmPasswordVisibleField;

    @FXML
    private Button toggleNewPasswordButton;

    @FXML
    private Button toggleConfirmPasswordButton;

    @FXML
    private Button resetButton;

    @FXML
    private Label errorLabel;

    private String phoneNumber;
    private AdminBusinessService adminService;
    private Stage stage;

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setAdminService(AdminBusinessService adminService) {
        this.adminService = adminService;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @FXML
    public void initialize() {
        errorLabel.setText("");
    }

    @FXML
    private void toggleNewPasswordVisibility() {
        boolean isPasswordVisible = newPasswordVisibleField.isVisible();
        newPasswordField.setVisible(!isPasswordVisible);
        newPasswordField.setManaged(!isPasswordVisible);
        newPasswordVisibleField.setVisible(isPasswordVisible);
        newPasswordVisibleField.setManaged(isPasswordVisible);
        
        if (isPasswordVisible) {
            newPasswordField.setText(newPasswordVisibleField.getText());
            newPasswordField.requestFocus();
        } else {
            newPasswordVisibleField.setText(newPasswordField.getText());
            newPasswordVisibleField.requestFocus();
        }
    }

    @FXML
    private void toggleConfirmPasswordVisibility() {
        boolean isPasswordVisible = confirmPasswordVisibleField.isVisible();
        confirmPasswordField.setVisible(!isPasswordVisible);
        confirmPasswordField.setManaged(!isPasswordVisible);
        confirmPasswordVisibleField.setVisible(isPasswordVisible);
        confirmPasswordVisibleField.setManaged(isPasswordVisible);
        
        if (isPasswordVisible) {
            confirmPasswordField.setText(confirmPasswordVisibleField.getText());
            confirmPasswordField.requestFocus();
        } else {
            confirmPasswordVisibleField.setText(confirmPasswordField.getText());
            confirmPasswordVisibleField.requestFocus();
        }
    }

    @FXML
    private void handleResetPassword() {
        errorLabel.setText("");
        
        String newPassword = newPasswordField.isVisible() ? newPasswordField.getText() : newPasswordVisibleField.getText();
        String confirmPassword = confirmPasswordField.isVisible() ? confirmPasswordField.getText() : confirmPasswordVisibleField.getText();

        if (newPassword.isEmpty()) {
            errorLabel.setText("New password is required");
            return;
        }

        if (newPassword.length() < 6) {
            errorLabel.setText("Password must be at least 6 characters");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            errorLabel.setText("Passwords do not match");
            return;
        }

        if (adminService == null) {
            errorLabel.setText("Service not initialized");
            return;
        }

        try {
            BaseResponse<AdminDTO> response = adminService.resetFirstTimePasswordLogic(phoneNumber, newPassword);

            if (response.isSuccess()) {
                showMainServerUI();
            } else {
                errorLabel.setText(response.getMessage());
            }
        } catch (Exception e) {
            errorLabel.setText("Failed to reset password: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showMainServerUI() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/server-view.fxml"));
            Parent root = loader.load();
            
            ServerController controller = loader.getController();
            com.iti.jets.server.config.ServerDependencyContainer context = new com.iti.jets.server.config.ServerDependencyContainer();
            controller.setApplicationContext(context);
            
            Scene scene = new Scene(root, 1000, 750);
            stage.setTitle("Chat Server - Management Console");
            stage.setScene(scene);
            stage.setMinWidth(900);
            stage.setMinHeight(700);
            stage.setResizable(true);
            
            // Handle window close event
            stage.setOnCloseRequest(event -> {
                controller.stopServer();
            });
        } catch (Exception e) {
            errorLabel.setText("Failed to load server UI: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

