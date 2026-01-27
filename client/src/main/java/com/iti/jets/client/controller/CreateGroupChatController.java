package com.iti.jets.client.controller;

import com.iti.jets.client.service.ContactClientService;
import com.iti.jets.client.service.GroupChatClientService;
import com.iti.jets.client.util.AlertFactory;
import com.iti.jets.client.util.SessionManager;
import com.iti.jets.client.util.ui.ProfilePicUtil;
import com.iti.jets.common.dto.model.GroupChatDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
import com.iti.jets.common.dto.response.ChatContactDTO;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;

public class CreateGroupChatController {

    @FXML
    private TextField groupNameField;

    @FXML
    private TextArea groupDescriptionField;

    @FXML
    private VBox contactListContainer;

    @FXML
    private Label selectedCountLabel;

    @FXML
    private Button createButton;

    private final ContactClientService contactClientService = new ContactClientService();
    private final GroupChatClientService groupChatClientService = new GroupChatClientService();

    private final List<ChatContactDTO> contacts = new ArrayList<>();
    private final ObservableList<Integer> selectedContactIds =
            FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        loadContacts();
        setupValidation();
    }

    private void setupValidation() {
        createButton.disableProperty().bind(
                groupNameField.textProperty().isEmpty()
                        .or(Bindings.isEmpty(selectedContactIds))
        );
    }


    private void loadContacts() {
        try {
            BaseResponseWithListData<ChatContactDTO> response =
                    contactClientService.getContactList(SessionManager.getCurrentUser().getUserId());

            if (!response.isSuccess() || response.getData() == null) {
                AlertFactory.showError("Failed to load contacts");
                return;
            }

            contacts.addAll(response.getData());
            displayContacts();

        } catch (RemoteException e) {
            AlertFactory.showError("Connection error: Cannot reach server");
            e.printStackTrace();
        }
    }

    private void displayContacts() {
        contactListContainer.getChildren().clear();

        if (contacts.isEmpty()) {
            Label emptyLabel = new Label("No contacts available. Add friends first!");
            emptyLabel.getStyleClass().add("empty-state-label");
            contactListContainer.getChildren().add(emptyLabel);
            return;
        }

        for (ChatContactDTO contact : contacts) {
            contactListContainer.getChildren().add(createContactCheckboxItem(contact));
        }
    }

    private HBox createContactCheckboxItem(ChatContactDTO contact) {
        HBox row = new HBox(12);
        row.setPadding(new Insets(10));
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("contact-item");

        CheckBox checkBox = new CheckBox();
        checkBox.setOnAction(e -> handleContactSelection(contact.getUser().getUserId(), checkBox.isSelected()));

        Node avatar = ProfilePicUtil.createAvatar(
                contact.getUser().getUserName(),
                contact.getUser().getProfilePicturePath()
        );

        VBox info = new VBox(2);
        Label name = new Label(contact.getUser().getUserName());
        name.getStyleClass().add("contact-name");
        Label phone = new Label(contact.getUser().getPhoneNumber());
        phone.getStyleClass().add("contact-message");
        info.getChildren().addAll(name, phone);

        row.getChildren().addAll(checkBox, avatar, info);
        return row;
    }

    private void handleContactSelection(int userId, boolean selected) {
        if (selected) {
            if (!selectedContactIds.contains(userId)) {
                selectedContactIds.add(userId);
            }
        } else {
            selectedContactIds.remove(Integer.valueOf(userId));
        }

        updateSelectedCount();
    }

    private void updateSelectedCount() {
        selectedCountLabel.setText(selectedContactIds.size() + " member(s) selected");
    }

    @FXML
    private void handleCreateGroup() {
        String groupName = groupNameField.getText().trim();
        String groupDescription = groupDescriptionField.getText().trim();

        if (groupName.isEmpty()) {
            AlertFactory.showError("Please enter a group name");
            return;
        }

        if (selectedContactIds.isEmpty()) {
            AlertFactory.showError("Please select at least one member");
            return;
        }

        try {
            List<Integer> memberIds = new ArrayList<>(selectedContactIds);

            BaseResponse<GroupChatDTO> response = groupChatClientService.createGroupChat(
                    groupName,
                    groupDescription.isEmpty() ? null : groupDescription,
                    null, // Group picture can be added later
                    SessionManager.getCurrentUser().getUserId(),
                    memberIds
            );

            if (response.isSuccess()) {
                AlertFactory.showSuccess("Group created successfully!");
                closeWindow();

                // Refresh the chat controller to show the new group
                // This will be handled by the ChatController
            } else {
                AlertFactory.showError("Failed to create group: " + response.getMessage());
            }

        } catch (RemoteException e) {
            AlertFactory.showError("Connection error: Cannot reach server");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) groupNameField.getScene().getWindow();
        stage.close();
    }
}