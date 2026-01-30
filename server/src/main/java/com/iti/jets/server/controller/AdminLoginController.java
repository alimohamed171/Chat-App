package com.iti.jets.server.controller;

import com.iti.jets.common.dto.request.LoginRequestDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.server.config.ServerDependencyContainer;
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

public class AdminLoginController {

    @FXML
    private TextField phoneField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField passwordVisibleField;

    @FXML
    private Button togglePasswordButton;

    @FXML
    private Button loginButton;

    @FXML
    private Label errorLabel;

    private AdminBusinessService adminService;
    private Stage stage;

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
    private void togglePasswordVisibility() {
        boolean showPassword = !passwordVisibleField.isVisible();

        if (showPassword) {
            passwordVisibleField.setText(passwordField.getText());
            passwordVisibleField.setVisible(true);
            passwordVisibleField.setManaged(true);

            passwordField.setVisible(false);
            passwordField.setManaged(false);

            passwordVisibleField.requestFocus();
            passwordVisibleField.positionCaret(passwordVisibleField.getText().length());
        } else {
            passwordField.setText(passwordVisibleField.getText());
            passwordField.setVisible(true);
            passwordField.setManaged(true);

            passwordVisibleField.setVisible(false);
            passwordVisibleField.setManaged(false);

            passwordField.requestFocus();
            passwordField.positionCaret(passwordField.getText().length());
        }
    }


    @FXML
    private void handleLogin() {
        errorLabel.setText("");
        
        String phone = phoneField.getText().trim();
        String password = passwordField.isVisible() ? passwordField.getText() : passwordVisibleField.getText();

        if (phone.isEmpty()) {
            errorLabel.setText("Phone number is required");
            return;
        }

        if (password.isEmpty()) {
            errorLabel.setText("Password is required");
            return;
        }

        if (adminService == null) {
            errorLabel.setText("Service not initialized");
            return;
        }

        try {
            BaseResponse<AdminDTO> response = adminService.loginAdminLogic(
                new LoginRequestDTO(phone, password, false)
            );

            if (response.isSuccess()) {
                showMainServerUI();
            }
            else {
                if (response.getMessage() != null && response.getMessage().startsWith("FIRST_TIME_LOGIN:")) {
                    String phoneNumber = response.getMessage().substring("FIRST_TIME_LOGIN:".length());
                    showPasswordResetUI(phoneNumber);
                } else {
                    errorLabel.setText(response.getMessage());
                }
            }
        } catch (Exception e) {
            errorLabel.setText("Login failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showMainServerUI() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/server-view.fxml"));
            Parent root = loader.load();
            
            ServerController controller = loader.getController();
            ServerDependencyContainer context = new ServerDependencyContainer();
            controller.setApplicationContext(context);
            
            Scene scene = new Scene(root, 1000, 750);
            stage.setTitle("Chat Server - Management Console");
            stage.setScene(scene);
            stage.setMinWidth(900);
            stage.setMinHeight(700);
            
            // Handle window close event
            stage.setOnCloseRequest(event -> {
                controller.stopServer();
            });
        } catch (Exception e) {
            errorLabel.setText("Failed to load server UI: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showPasswordResetUI(String phoneNumber) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/password-reset-view.fxml"));
            Parent root = loader.load();
            
            PasswordResetController controller = loader.getController();
            controller.setPhoneNumber(phoneNumber);
            controller.setAdminService(adminService);
            controller.setStage(stage);
            
            Scene scene = new Scene(root, 600, 500);
            stage.setTitle("Password Reset Required");
            stage.setScene(scene);
            stage.setResizable(false);
        } catch (Exception e) {
            errorLabel.setText("Failed to load password reset UI: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

