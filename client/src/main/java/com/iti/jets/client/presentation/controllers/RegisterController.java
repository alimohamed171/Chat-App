package com.iti.jets.client.presentation.controllers;

import com.iti.jets.client.network.RmiManager;
import com.iti.jets.common.model.dto.UserRegistrationRequest;
import com.iti.jets.common.model.dto.UserRegistrationResponse;
import com.iti.jets.common.enums.Gender;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.rmi.RemoteException;
public class RegisterController {

    @FXML private TextField phoneNumberField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField emailField;
    @FXML private ComboBox<Gender> genderComboBox;
    @FXML private TextField countryField;
    @FXML private DatePicker dateOfBirthPicker;
    @FXML private TextArea bioField;
    @FXML private TextField profilePicturePathField;

    @FXML
    public void initialize() {
        genderComboBox.getItems().setAll(Gender.values());
    }

    @FXML
    public void handleRegister() {

        UserRegistrationRequest newUser = new UserRegistrationRequest(
                phoneNumberField.getText(),
                usernameField.getText(),
                passwordField.getText(),
                emailField.getText(),
                genderComboBox.getValue(),
                countryField.getText(),
                dateOfBirthPicker.getValue(),
                bioField.getText(),
                profilePicturePathField.getText()
        );

        try {
            UserRegistrationResponse response =
                    RmiManager.getInstance().getUserService().registerUser(newUser);

            if (response.isSuccess()) {
                showAlert(Alert.AlertType.INFORMATION, "Success", response.getMessage());
            } else {
                showAlert(Alert.AlertType.ERROR, "Registration Failed", response.getMessage());
            }

        } catch (RemoteException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Connection Error", "Could not reach server.");
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
