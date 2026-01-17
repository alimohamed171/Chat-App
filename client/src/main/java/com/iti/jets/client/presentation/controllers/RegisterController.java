package com.iti.jets.client.presentation.controllers;

import com.iti.jets.client.ClientMain;
import com.iti.jets.client.network.RmiManager;
import com.iti.jets.common.enums.Countries;
import com.iti.jets.common.enums.Gender;
import com.iti.jets.common.model.dto.response.BaseResponse;
import com.iti.jets.common.model.dto.request.user.UserRegistrationRequest;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.rmi.RemoteException;
import java.time.LocalDate;

public class RegisterController {

    public Button nextButton;
    @FXML
    private VBox step1;
    @FXML
    private VBox step2;
    @FXML
    private VBox step3;
    @FXML
    private Label stepLabel;
    @FXML
    private Label errorLabel;
    @FXML
    private TextField phoneField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private PasswordField confirmPasswordField;
    @FXML
    private TextField usernameField;
    @FXML
    private TextField emailField;
    @FXML
    private ComboBox<Gender> genderCombo;
    @FXML
    private ComboBox<Countries> countryCombo;
    @FXML
    private DatePicker birthDatePicker;
    @FXML
    private TextArea bioArea;
    @FXML
    private ImageView profileImageView;
    @FXML
    private Label pictureNameLabel;

    private File selectedProfilePicture;

    private int currentStep = 1;

    @FXML
    public void initialize() {
        genderCombo.getItems().setAll(Gender.values());
        countryCombo.getItems().addAll(Countries.values());
        showStep(1);
    }

    private boolean validateStep1() {

        String phone = phoneField.getText().trim();
        String password = passwordField.getText();
        String confirm = confirmPasswordField.getText();

        if (phone.isEmpty()) {
            showError("Phone number is required");
            return false;
        }

        if (!phone.matches("^01\\d{9}$")) {
            showError("Phone number must be 11 digits and start with 01");
            return false;
        }

        if (password.isEmpty()) {
            showError("Password is required");
            return false;
        }

        if (password.length() < 8 ||
                !password.matches(".*[A-Za-z].*") ||
                !password.matches(".*\\d.*")) {

            showError("Password must be at least 8 characters and contain letters and numbers");
            return false;
        }

        if (!password.equals(confirm)) {
            showError("Passwords do not match");
            return false;
        }

        return true;
    }
    private boolean validateStep2() {

        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();

        if (username.isEmpty()) {
            showError("Username is required");
            return false;
        }

        if (email.isEmpty()) {
            showError("Email is required");
            return false;
        }

        if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            showError("Please enter a valid email address");
            return false;
        }
        if(genderCombo.getValue() == null)
        {
            showError("Gender is required");
            return false;
        }

        return true;
    }
    private boolean validateStep3()
    {
        if(countryCombo.getValue() == null)
        {
            showError("Country is required");
            return false;
        }
        if (birthDatePicker.getValue() == null)
        {
            showError("Birth Date is required");
            return false;
        }
        LocalDate today = LocalDate.now();
        if(birthDatePicker.getValue().isAfter(today.minusYears(3)))
        {
            showError("Age must be greater than 3 years");
            return false;
        }
        return true;
    }

    @FXML
    private void handleNext() {
        errorLabel.setVisible(false);

        if (currentStep == 1) {
            if (validateStep1()) {
                showStep(2);
            }

        } else if (currentStep == 2) {
            if (validateStep2()) {
                showStep(3);
            }
        } else {
            if (validateStep3())
                handleRegister();
        }
    }

    @FXML
    private void handleBack() {
        if (currentStep > 1) {
            showStep(currentStep - 1);
        }
    }

    private void showStep(int step) {
        currentStep = step;

        step1.setVisible(step == 1);
        step1.setManaged(step == 1);

        step2.setVisible(step == 2);
        step2.setManaged(step == 2);

        step3.setVisible(step == 3);
        step3.setManaged(step == 3);

        stepLabel.setText("Step " + step + " of 3");
        nextButton.setText(step == 3 ? "Submit" : "Next");
    }

    @FXML
    private void handleLogin() {
        try {
            ClientMain.showLogin();
        } catch (Exception e) {
            errorLabel.setText("Error loading login page");
            errorLabel.setVisible(true);
        }
    }

    private void handleRegister() {
        UserRegistrationRequest request = new UserRegistrationRequest(
                phoneField.getText(),
                usernameField.getText(),
                passwordField.getText(),
                emailField.getText(),
                genderCombo.getValue(),
                countryCombo.getValue().toString(),
                birthDatePicker.getValue(),
                bioArea.getText(),
                null,
                selectedProfilePicture
        );

        try {
            BaseResponse<Integer> response =
                    RmiManager.getInstance()
                            .getUserService()
                            .registerUser(request);

            if (response.isSuccess()) {
                showAlert(Alert.AlertType.INFORMATION, "Success", response.getMessage());
                handleLogin();
            } else {
                showError(response.getMessage());
            }

        } catch (RemoteException e) {
            System.out.println(e.getMessage());
            showError("Could not reach server");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }



    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private boolean isValidImageFile(File file) {

        String name = file.getName().toLowerCase();

        boolean validExtension =
                name.endsWith(".png") ||
                        name.endsWith(".jpg") ||
                        name.endsWith(".jpeg");

        long maxSize = 2 * 1024 * 1024; // 2 MB

        return validExtension && file.length() <= maxSize;
    }

    @FXML
    private void handleChoosePicture() {

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose Profile Picture");

        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Image Files", "*.png", "*.jpg", "*.jpeg"
                )
        );

        File file = chooser.showOpenDialog(
                profileImageView.getScene().getWindow()
        );

        if (file != null) {

            if (!isValidImageFile(file)) {
                showError("Image must be JPG or PNG and less than 2MB");
                return;
            }

            selectedProfilePicture = file;
            pictureNameLabel.setText(file.getName());

            Image image = new Image(file.toURI().toString());
            profileImageView.setImage(image);
        }
    }
}
