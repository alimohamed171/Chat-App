package com.iti.jets.client.presentation.controllers;


import com.iti.jets.client.ClientMain;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML
    private TextField phoneField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    private void handleLogin() {
        String phone = phoneField.getText();
        String password = passwordField.getText();

        if (phone.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please fill in all fields");
            errorLabel.setVisible(true);
            return;
        }

//        try {
//            ClientMain.showChat();
//        } catch (Exception e) {
//            errorLabel.setText("Error loading chat");
//            errorLabel.setVisible(true);
//        }
    }

//    @FXML
//    private void handleRegister() {
//        try {
//            ClientMain.showRegister();
//        } catch (Exception e) {
//            errorLabel.setText("Error loading register page");
//            errorLabel.setVisible(true);
//        }
//    }
}
