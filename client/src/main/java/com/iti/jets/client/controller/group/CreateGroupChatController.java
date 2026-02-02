package com.iti.jets.client.controller.group;

import com.iti.jets.client.service.contact.ContactClientService;
import com.iti.jets.client.service.group.GroupChatClientService;
import com.iti.jets.client.util.helper.AlertFactory;
import com.iti.jets.client.util.helper.SessionManager;
import com.iti.jets.client.util.ui.ProfilePicUtil;
import com.iti.jets.common.dto.model.GroupChatDTO;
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
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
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

    @FXML
    private StackPane groupImageContainer;

    @FXML
    private Label groupImagePlaceholder;

    @FXML
    private Button uploadImageButton;

    private final ContactClientService contactClientService = new ContactClientService();
    private final GroupChatClientService groupChatClientService = new GroupChatClientService();

    private final List<ChatContactDTO> contacts = new ArrayList<>();
    private final ObservableList<Integer> selectedContactIds = FXCollections.observableArrayList();

    private String selectedImagePath = null;

    // Callback to notify parent controller
    private java.util.function.Consumer<GroupChatDTO> onGroupCreated;

    public void setOnGroupCreated(java.util.function.Consumer<GroupChatDTO> callback) {
        this.onGroupCreated = callback;
    }


    @FXML
    private void initialize() {
        loadContacts();
        setupValidation();
        setupGroupImagePlaceholder();
    }

    private void setupValidation() {
        createButton.disableProperty().bind(
                groupNameField.textProperty().isEmpty()
                        .or(Bindings.isEmpty(selectedContactIds))
        );
    }

    private void setupGroupImagePlaceholder() {
        groupImagePlaceholder.setText("📷");
        groupImagePlaceholder.setStyle("-fx-font-size: 40px; -fx-text-fill: #0ea5a4;");

        Circle clip = new Circle();
        clip.radiusProperty().bind(groupImageContainer.widthProperty().divide(2));
        clip.centerXProperty().bind(groupImageContainer.widthProperty().divide(2));
        clip.centerYProperty().bind(groupImageContainer.heightProperty().divide(2));

        groupImageContainer.setClip(clip);

        groupImageContainer.getStyleClass().add("group-image-container");
        groupImageContainer.setCursor(Cursor.HAND);

        groupImageContainer.setOnMouseClicked(e -> handleUploadImage());
    }

    @FXML
    private void handleUploadImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Group Image");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );

        File selectedFile = fileChooser.showOpenDialog(groupImageContainer.getScene().getWindow());

        if (selectedFile != null) {
            selectedImagePath = selectedFile.getAbsolutePath();
            displayGroupImage(selectedImagePath);
        }
    }

    private void displayGroupImage(String imagePath) {
        Image image = new Image(new File(imagePath).toURI().toString());

        ImageView imageView = new ImageView(image);

        // Keep aspect ratio
        imageView.setPreserveRatio(true);

        // Fit inside fixed size
        imageView.setFitWidth(120);
        imageView.setFitHeight(120);

        // Circular clip
        Circle clip = new Circle(60, 60, 60); // radius = half of container
        imageView.setClip(clip);

        groupImageContainer.getChildren().setAll(imageView);
        uploadImageButton.setText("Change Image");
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
                    selectedImagePath,
                    SessionManager.getCurrentUser().getUserId(),
                    memberIds
            );

            if (response.isSuccess()) {
                AlertFactory.showSuccess("Group created successfully!");
                GroupChatDTO newGroup = response.getData();

                // ✅ Notify the ChatController (sender side)
                if (onGroupCreated != null) {
                    onGroupCreated.accept(newGroup);
                }

                closeWindow();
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