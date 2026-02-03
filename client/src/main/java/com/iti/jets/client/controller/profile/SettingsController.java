package com.iti.jets.client.controller.profile;

import com.iti.jets.client.service.profile.SettingsService;
import com.iti.jets.client.util.helper.AlertFactory;
import com.iti.jets.client.util.helper.SessionManager;
import com.iti.jets.client.util.ui.ProfilePicUtil;
import com.iti.jets.common.dto.request.UpdateUserDataRequestDTO;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;

public class SettingsController {

    @FXML
    private ImageView settingsAvatarImage;
    @FXML
    private Label settingsAvatar;
    @FXML
    private TextField displayNameField;
    @FXML
    private TextArea bioField;

    private String profilePicturePath;

    private final SettingsService settingsService = new SettingsService();

    @FXML
    private void initialize() {
        // Load user data on initialization
        loadUserData();
    }

    private void loadUserData() {
        if(SessionManager.getCurrentUser().getProfilePicturePath() == null){
            settingsAvatarImage.setVisible(false);
            settingsAvatar.setVisible(true);

            settingsAvatar.setGraphic(ProfilePicUtil.createAvatar(
                    SessionManager.getCurrentUser().getUserName(),
                    SessionManager.getCurrentUser().getProfilePicturePath(), 80)
            );
        }else{
            settingsAvatarImage.setVisible(true);
            settingsAvatar.setVisible(false);
            File file = new File(SessionManager.getCurrentUser().getProfilePicturePath());
            Image image = new Image(file.toURI().toString());
            settingsAvatarImage.setImage(image);
        }
        displayNameField.setText(SessionManager.getCurrentUser().getUserName());
        bioField.setText(SessionManager.getCurrentUser().getBio());
    }

    @FXML
    private void handleChangePhoto() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Profile Photo");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );

        File selectedFile = fileChooser.showOpenDialog(displayNameField.getScene().getWindow());
        if (selectedFile != null) {
            try {
                profilePicturePath = selectedFile.getAbsolutePath();

                Image image = new Image(selectedFile.toURI().toString());
                settingsAvatar.setVisible(false);
                settingsAvatarImage.setVisible(true);
                settingsAvatarImage.setImage(image);
            } catch (Exception e) {
                System.out.println("Failed to load image: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleSaveChanges() {
        String displayName = displayNameField.getText().trim();
        String bio = bioField.getText().trim();

        if (displayName.isEmpty()) {
            AlertFactory.showError("Display name cannot be empty");
            return;
        }
        if(bio.length() > 200)
        {
            AlertFactory.showError("Bio length should be less than 200 Characters");
            return ;
        }

        UpdateUserDataRequestDTO request = new UpdateUserDataRequestDTO(SessionManager.getCurrentUser().getUserId(),
                displayName,
                bio,
                profilePicturePath);

        settingsService.updateUserData(request);

        closeDialog();
    }

    @FXML
    private void handleCancel() {
        closeDialog();
    }

    private void closeDialog() {
        if (displayNameField.getScene() != null) {
            Stage stage = (Stage) displayNameField.getScene().getWindow();
            stage.close();
        }
    }
}