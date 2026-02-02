package com.iti.jets.client.service.profile;

import com.iti.jets.client.util.ui.ChatStatusUtil;
import com.iti.jets.client.util.ui.ProfilePicUtil;
import com.iti.jets.common.dto.response.ChatContactDTO;
import javafx.animation.TranslateTransition;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class ProfilePanelService {
    private final ChatContactDTO selectedContact;
    private final VBox profilePanel;
    private final Label profileAvatar;
    private final Label profileName;
    private final Label profileStatus;
    private final Label profilePhone;
    private final Label profileAbout;
    private final Label profileEmail;
    private final Label profileCountry;
    private final Label profileGender;
    private final Label profileDateOfBirth;

    public ProfilePanelService(ChatContactDTO selectedContact,
                               VBox profilePanel,
                               Label profileAvatar,
                               Label profileName,
                               Label profileStatus,
                               Label profilePhone,
                               Label profileAbout,
                               Label profileEmail,
                               Label profileCountry,
                               Label profileGender,
                               Label profileDateOfBirth) {

        this.selectedContact = selectedContact;
        this.profilePanel = profilePanel;
        this.profileAvatar = profileAvatar;
        this.profileName = profileName;
        this.profileStatus = profileStatus;
        this.profilePhone = profilePhone;
        this.profileAbout = profileAbout;
        this.profileEmail = profileEmail;
        this.profileCountry = profileCountry;
        this.profileGender = profileGender;
        this.profileDateOfBirth = profileDateOfBirth;
    }

    public void populateProfileInfo() {
        var user = selectedContact.getUser();

        profileAvatar.setGraphic(ProfilePicUtil.createAvatar(
                user.getUserName(),
                user.getProfilePicturePath(),80
        ));

        profileName.setText(user.getUserName());
        ChatStatusUtil.updateChatHeaderStatus(profileStatus, user);
        profilePhone.setText(user.getPhoneNumber());
        profileEmail.setText(user.getEmail());

        profileAbout.setText(
                user.getBio() != null && !user.getBio().isBlank()
                        ? user.getBio()
                        : "No bio available"
        );

        profileDateOfBirth.setText(user.getDateOfBirth().toString());
        profileGender.setText(user.getGender().getDisplayName());
        profileCountry.setText(user.getCountry().getDisplayName());
    }

    public void showProfilePanel() {
        profilePanel.setManaged(true);
        profilePanel.setVisible(true);

        profilePanel.setTranslateX(280);

        TranslateTransition tt = new TranslateTransition(Duration.millis(250), profilePanel);
        tt.setToX(0);
        tt.play();
    }

    public void hideProfilePanel() {
        if (!profilePanel.isVisible()) return;

        TranslateTransition tt = new TranslateTransition(Duration.millis(250), profilePanel);
        tt.setToX(280);

        tt.setOnFinished(e -> {
            profilePanel.setVisible(false);
            profilePanel.setManaged(false);
        });

        tt.play();
    }
}
