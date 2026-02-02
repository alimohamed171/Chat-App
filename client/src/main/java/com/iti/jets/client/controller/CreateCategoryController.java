package com.iti.jets.client.controller;

import com.iti.jets.client.network.RmiManager;
import com.iti.jets.client.service.ContactClientService;
import com.iti.jets.client.service.GroupChatClientService;
import com.iti.jets.client.util.AlertFactory;
import com.iti.jets.client.util.SessionManager;
import com.iti.jets.client.util.ui.ProfilePicUtil;
import com.iti.jets.common.dto.model.GroupChatDTO;
import com.iti.jets.common.dto.request.CreateNewCategoryDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
import com.iti.jets.common.dto.response.ChatContactDTO;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;

public class CreateCategoryController {

    @FXML
    private TextField categoryNameField;

    @FXML
    private VBox contactListContainer;

    @FXML
    private Label selectedCountLabel;

    @FXML
    private Button createButton;

    private final ContactClientService contactClientService = new ContactClientService();

    private final List<ChatContactDTO> contacts = new ArrayList<>();
    private final ObservableList<Integer> selectedContactIds = FXCollections.observableArrayList();
    private ChatController parentController;

    public void setParentController(ChatController parentController) {
        this.parentController = parentController;
    }
    @FXML
    private void initialize() {
        loadContacts();
        setupValidation();
    }

    private void setupValidation() {
        createButton.disableProperty().bind(
                categoryNameField.textProperty().isEmpty()
                        .or(Bindings.isEmpty(selectedContactIds))
        );
    }

    private void loadContacts() {
        try{
            BaseResponseWithListData<ChatContactDTO> response =
                    contactClientService.getContactList(SessionManager.getCurrentUser().getUserId());

            if (!response.isSuccess() || response.getData() == null) {
                AlertFactory.showError("Failed to load contacts");
                return;
            }

            contacts.addAll(response.getData().stream()
                    .filter(chatContactDTO -> chatContactDTO.getCategory() == null || chatContactDTO.getCategory().trim().isEmpty())
                    .toList()
            );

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
            contactListContainer.getChildren().add(createEnhancedContactCheckboxItem(contact));
        }
    }

    private HBox createEnhancedContactCheckboxItem(ChatContactDTO contact) {
        HBox row = new HBox(12);
        row.setPadding(new Insets(12, 16, 12, 16));
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("contact-checkbox-item");

        CheckBox checkBox = new CheckBox();
        checkBox.getStyleClass().add("modern-checkbox");

        Node avatar = ProfilePicUtil.createAvatar(
                contact.getUser().getUserName(),
                contact.getUser().getProfilePicturePath()
        );

        VBox info = new VBox(4);
        Label name = new Label(contact.getUser().getUserName());
        name.getStyleClass().add("contact-name");

        Label phone = new Label(contact.getUser().getPhoneNumber());
        phone.getStyleClass().add("contact-message");

        info.getChildren().addAll(name, phone);
        row.getChildren().addAll(checkBox, avatar, info);

        // Checkbox action
        checkBox.selectedProperty().addListener((obs, oldVal, selected) -> {
            handleContactSelection(contact.getUser().getUserId(), selected);
            row.pseudoClassStateChanged(PseudoClass.getPseudoClass("selected"), selected);
        });

        // Click anywhere on row
        row.setOnMouseClicked(e -> {
            if (!(e.getTarget() instanceof CheckBox)) {
                checkBox.setSelected(!checkBox.isSelected());
            }
        });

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
        selectedCountLabel.setStyle(
                selectedContactIds.isEmpty() ?
                        "-fx-text-fill: #9ca3af;" :
                        "-fx-text-fill: #0ea5a4; -fx-font-weight: bold;"
        );
    }

    @FXML
    private void handleCreateCategory() {
        String categoryName = categoryNameField.getText().trim();

        if (categoryName.isEmpty()) {
            AlertFactory.showError("Please enter a category name");
            return;
        }

        if (selectedContactIds.isEmpty()) {
            AlertFactory.showError("Please select at least one member");
            return;
        }

        try {
            List<Integer> memberIds = new ArrayList<>(selectedContactIds);


            BaseResponse<Void> response = RmiManager.getInstance().getContactService().createCategory(
                    new CreateNewCategoryDTO(
                            SessionManager.getCurrentUser().getUserId(),
                            memberIds,
                            categoryName)
            );

            if (response.isSuccess()) {
                AlertFactory.showSuccess("Category created successfully!");
                parentController.updateContactsCategory(memberIds, categoryName);
                closeWindow();
            } else {
                AlertFactory.showError("Failed to create category: " + response.getMessage());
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
        Stage stage = (Stage) categoryNameField.getScene().getWindow();
        stage.close();
    }
}