package com.iti.jets.client.controller.auth;

import com.iti.jets.client.service.auth.RegisterService;
import com.iti.jets.client.util.helper.ViewManager;
import com.iti.jets.common.dto.request.RegisterRequestDTO;
import com.iti.jets.common.enums.Countries;
import com.iti.jets.common.enums.Gender;
import com.iti.jets.common.util.ValidationUtility;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.VBox;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;

import java.io.File;

public class RegisterController {

    @FXML
    private Button nextButton;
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
    private ComboBox<Countries> countryCombo;
    @FXML
    private DatePicker birthDatePicker;
    @FXML
    private TextArea bioArea;
    @FXML
    private Label pictureNameLabel;
    @FXML
    private Circle profileCircle;
    @FXML
    private RadioButton maleRadio;
    @FXML
    private RadioButton femaleRadio;
    @FXML
    private ToggleGroup genderGroup;
    @FXML
    private Label lengthLabel;
    @FXML
    private Label letterLabel;
    private final RegisterService registerService = new RegisterService();

    private File selectedProfilePicture;

    private int currentStep = 1;

    @FXML
    public void initialize() {
        countryCombo.getItems().addAll(Countries.values());
        setupPasswordListeners();
        showStep(1);
        addLengthLimiter(usernameField, 20);
        addLengthLimiter(phoneField, 11);
        addLengthLimiter(passwordField, 32);
        addLengthLimiter(confirmPasswordField, 32);
        addLengthLimiter(emailField, 32);

    }

    private void addLengthLimiter(TextField field, int maxLength) {
        field.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.length() > maxLength) {
                field.setText(oldVal);
            }
        });
    }
    private void setupPasswordListeners() {
        passwordField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.length() >= 8) {
                if (!lengthLabel.getStyleClass().contains("success-text")) {
                    lengthLabel.getStyleClass().add("success-text");
                }
                lengthLabel.setText("✔ At least 8 characters");
            } else {
                lengthLabel.getStyleClass().remove("success-text");
                lengthLabel.setText("● At least 8 characters");
            }

            if (newVal.matches(".*[A-Za-z].*")) {
                if (!letterLabel.getStyleClass().contains("success-text")) {
                    letterLabel.getStyleClass().add("success-text");
                }
                letterLabel.setText("✔ Contains at least one letter");
            } else {
                letterLabel.getStyleClass().remove("success-text");
                letterLabel.setText("● Contains at least one letter");
            }
        });

        confirmPasswordField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.isEmpty() && !newVal.equals(passwordField.getText())) {
                if (!confirmPasswordField.getStyleClass().contains("error-border")) {
                    confirmPasswordField.getStyleClass().add("error-border");
                }
            } else {
                confirmPasswordField.getStyleClass().remove("error-border");
            }
        });
    }
    private boolean validateStep1() {
        String phone = phoneField.getText().trim();
        String password = passwordField.getText();
        String confirm = confirmPasswordField.getText();

        if (phone.isEmpty()) {
            showError("Phone number is required");
            return false;
        }

        if (!ValidationUtility.isValidPhoneNumber(phone)) {
            showError("Phone number must be 11 digits and start with 01");
            return false;
        }

        if (password.isEmpty()) {
            showError("Password is required");
            return false;
        }

        if (!ValidationUtility.isStrongPassword(password)) {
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

        if (!ValidationUtility.isValidEmail(email)) {
            showError("Please enter a valid email address");
            return false;
        }

        if (genderGroup.getSelectedToggle() == null) {
            showError("Gender is required");
            return false;
        }

        return true;
    }

    private boolean validateStep3() {
        if(countryCombo.getValue() == null) {
            showError("Country is required");
            return false;
        }

        if (birthDatePicker.getValue() == null) {
            showError("Birth Date is required");
            return false;
        }

        if(!ValidationUtility.isValidDateOfBirth(birthDatePicker.getValue())) {
            showError("Age must be greater than 3 years");
            return false;
        }
        if(bioArea.getText().length() > 200)
        {
            showError("Bio length should be less than 200 Characters");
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

            if (validateStep3()) {
                Gender selectedGender = maleRadio.isSelected() ? Gender.MALE : Gender.FEMALE;
                RegisterRequestDTO request = new RegisterRequestDTO(
                        phoneField.getText(),
                        usernameField.getText(),
                        passwordField.getText(),
                        emailField.getText(),
                        selectedGender,
                        countryCombo.getValue(),
                        birthDatePicker.getValue(),
                        bioArea.getText(),
                        null,
                        selectedProfilePicture
                );
                try{
                    registerService.performRegister(request);
                }catch(Exception e)
                {
                    showError("couldn't connect to server");
                }
            }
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
            ViewManager.getInstance().showLogin();
        } catch (Exception e) {
            errorLabel.setText("Error loading login page");
            errorLabel.setVisible(true);
        }
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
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

        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg"));

        File file = chooser.showOpenDialog(pictureNameLabel.getScene().getWindow());
        if (file != null) {
            if (!isValidImageFile(file)) {
                showError("Image must be JPG or PNG and less than 2MB");
                return;
            }

            selectedProfilePicture = file;
            pictureNameLabel.setText(file.getName());

            Image image = new Image(file.toURI().toString());
            profileCircle.setFill(new ImagePattern(image));
        }
    }
}
