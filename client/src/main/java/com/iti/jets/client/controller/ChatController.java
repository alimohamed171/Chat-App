package com.iti.jets.client.controller;

import com.iti.jets.client.service.ContactClientService;
import com.iti.jets.client.service.MessageService;
import com.iti.jets.client.service.ProfilePanelService;
import com.iti.jets.client.service.UpdateStatusService;
import com.iti.jets.client.util.PopupWindowFactory;
import com.iti.jets.client.util.SessionManager;
import com.iti.jets.client.util.ViewManager;
import com.iti.jets.client.util.ui.*;
import com.iti.jets.common.dto.model.MessageDTO;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
import com.iti.jets.common.dto.response.ChatContactDTO;
import com.iti.jets.common.dto.response.IncomingFriendRequestDTO;
import com.iti.jets.common.enums.MessageType;
import com.iti.jets.common.enums.UserStatus;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.io.File;
import java.rmi.RemoteException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ChatController {

    @FXML
    private MenuButton statusMenuButton;
    @FXML
    private Circle statusCircle;
    @FXML
    private VBox contactList;
    @FXML
    private VBox messageList;
    @FXML
    private VBox profilePanel;

    @FXML
    private HBox chatHeader;
    @FXML
    private HBox chatBottom;

    @FXML
    private ScrollPane messageScrollPane;
    @FXML
    private TextArea messageInput;

    @FXML
    private Label chatHeaderName;
    @FXML
    private Label chatHeaderStatus;
    @FXML
    private Label profileAvatar;
    @FXML
    private Label profileName;
    @FXML
    private Label profileStatus;
    @FXML
    private Label profilePhone;
    @FXML
    private Label profileAbout;

    @FXML
    private Button contactsTabButton;
    @FXML
    private Button requestsTabButton;
    @FXML
    private ImageView userAvatarImage;
    @FXML
    private Label userNameLabel;


    private boolean showingRequests = false;

    private final ContactClientService contactClientService = new ContactClientService();

    private List<IncomingFriendRequestDTO> incomingRequests;

    private UpdateStatusService updateStatusService = new UpdateStatusService();
    private final List<ChatContactDTO> contacts = new ArrayList<>();

    private ChatContactDTO selectedContact;
    private int selectedChatId;
    private VBox emptyConversationState;

    @FXML
    private void initialize() {
        configureStatusMenu();
        loadCurrentUserData();
        showContacts();
    }

    private void loadCurrentUserData() {
        var user = SessionManager.getCurrentUser();
        if (user == null) return;


        userNameLabel.setText(user.getUserName());

        String picPath = user.getProfilePicturePath();
        if (picPath != null && !picPath.isBlank()) {
            File file = new File(picPath);

            if (file.exists()) {
                userAvatarImage.setImage(new Image(file.toURI().toString(), true));
            }
        }

        UserStatus status = user.getUserStatus();
        statusMenuButton.setText(Helper.capitalize(status.name().toLowerCase()));
        statusCircle.setFill(ChatStatusUtil.mapStatusToColor(status));
    }


    // to switch between contacts and requests
    @FXML
    private void showContacts() {
        showingRequests = false;

        contactsTabButton.getStyleClass().setAll("tab-active");
        requestsTabButton.getStyleClass().setAll("tab-inactive");
        loadContactsFromServer();
    }

    @FXML
    private void showFriendRequests() {
        showingRequests = true;

        contactsTabButton.getStyleClass().setAll("tab-inactive");
        requestsTabButton.getStyleClass().setAll("tab-active");

        loadFriendRequests();
    }

    private void configureStatusMenu() {
        bindStatus("Available", Color.GREEN);
        bindStatus("Busy", Color.RED);
        bindStatus("Away", Color.ORANGE);
        bindStatus("Appear Offline", Color.GRAY);

        bindMenuAction("Settings", () -> System.out.println("Open Settings"));
        bindMenuAction("Sign Out", this::handleLogout);
    }

    private void bindStatus(String text, Color color) {
        statusMenuButton.getItems().stream()
                .filter(item -> text.equals(item.getText()))
                .findFirst()
                .ifPresent(item -> item.setOnAction(e -> {
                    statusMenuButton.setText(text);
                    statusCircle.setFill(color);
                    updateStatusService.updateStatus(mapStatus(text));
                }));
    }

    private UserStatus mapStatus(String text) {
        return switch (text) {
            case "Available" -> UserStatus.AVAILABLE;
            case "Busy" -> UserStatus.BUSY;
            case "Away" -> UserStatus.AWAY;
            case "Appear Offline" -> UserStatus.OFFLINE;
            default -> UserStatus.AVAILABLE;
        };
    }


    private void bindMenuAction(String text, Runnable action) {
        statusMenuButton.getItems().stream()
                .filter(item -> text.equals(item.getText()))
                .findFirst()
                .ifPresent(item -> item.setOnAction(e -> action.run()));
    }

    /* ===================== CONTACTS ===================== */
    private void loadContactsFromServer() {
        contacts.clear();

        try {
            BaseResponseWithListData<ChatContactDTO> response =
                    contactClientService.getContactList(SessionManager.getCurrentUser().getUserId());

            if (!response.isSuccess() || response.getData() == null) {
                showEmptyState();
                return;
            }

            contacts.addAll(response.getData());

            if (contacts.isEmpty()) {
                showEmptyState();
            } else {
                refreshContactListUI();
                selectContact(contacts.getFirst());
            }

        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    private void refreshContactListUI() {
        contactList.getChildren().clear();
        contacts.forEach(c -> contactList.getChildren().add(createContactItem(c)));
        chatHeader.setVisible(true);
        chatHeader.setManaged(true);

        chatBottom.setVisible(true);
        chatBottom.setManaged(true);
    }

    private HBox createContactItem(ChatContactDTO contact) {
        HBox root = new HBox(12);
        root.setAlignment(Pos.CENTER_LEFT);
        root.setPadding(new Insets(12));
        root.getStyleClass().add("contact-item");

        // Avatar with status indicator
        VBox avatarContainer = ContactItemUtil.createAvatarWithStatus(contact);

        // Contact info with last message
        VBox info = ContactItemUtil.createContactInfoWithMessage(contact);

        // Time of last message
        Label timeLabel = TimeUtil.createTimeLabel(contact.getLastMessageTime());

        root.getChildren().addAll(avatarContainer, info, timeLabel);
        root.setOnMouseClicked(e -> selectContact(contact));

        return root;
    }


    private void selectContact(ChatContactDTO contact) {
        if (contact == null) {
            return;
        }

        this.selectedContact = contact;

        chatHeaderName.setText(contact.getUser().getUserName());

        // Update chat header status with color and text
        ChatStatusUtil.updateChatHeaderStatus(chatHeaderStatus, contact.getUser());

        MessageService messageService = new MessageService(messageList, messageScrollPane);
        selectedChatId = messageService.loadMessagesForContact(contact);
    }

    /* ===================== ACTIONS ===================== */
    @FXML
    private void handleSendMessage() {
        String text = messageInput.getText().trim();
        if (text.isEmpty() || selectedContact == null) return;

        // 1. Build MessageDTO
        MessageDTO message = new MessageDTO();
        message.setChatId(selectedChatId);
        message.setSenderId(SessionManager.getCurrentUser().getUserId());
        message.setContent(text);
        message.setMessageType(MessageType.TEXT);
        message.setSentAt(LocalDateTime.now());

        // 2. Optimistically add to UI
        MessageService messageService = new MessageService(messageList, messageScrollPane);
        hideEmptyConversationState();
        messageService.addMessage(message, true);
        messageInput.clear();

        // 3. Send to server via RMI
        messageService.performSendingMessage(message);
    }

    @FXML
    private void handleLogout() {
        try {
            ViewManager.getInstance().showLogin();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void HandleAddContact() {
        try {
            PopupWindowFactory.showPopUpWindow("Add New Contacts", "/fxml/add-contact-view.fxml");
        } catch (RuntimeException e) {
            System.out.println("Failed to load the add contacts pop-up window: " + e.getMessage());
        }
    }

    private void loadFriendRequests() {
        contactList.getChildren().clear();

        try {
            BaseResponseWithListData<IncomingFriendRequestDTO> response =
                    contactClientService.getIncomingFriendRequests(SessionManager.getCurrentUser().getUserId());

            if (!response.isSuccess() || response.getData() == null) {
                EmptyStates.showEmptyFriendRequestsState(contactList);
                return;
            }

            if (response.getData().isEmpty()) {
                EmptyStates.showEmptyFriendRequestsState(contactList);
            } else {
                for (IncomingFriendRequestDTO req : response.getData()) {
                    contactList.getChildren().add(createFriendRequestItem(req));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private HBox createFriendRequestItem(IncomingFriendRequestDTO req) {
        String picPath = req.getProfileImageUrl();

        HBox row = new HBox(12);
        row.setPadding(new Insets(10));
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("contact-item");

        ImageView avatar = new ImageView();
        avatar.setFitWidth(40);
        avatar.setFitHeight(40);
        avatar.setClip(new Circle(20, 20, 20));
        if (picPath != null && !picPath.isBlank()) {
            File file = new File(picPath);

            if (file.exists()) {
                avatar.setImage(new Image(file.toURI().toString(), true));
            }
        }

        VBox info = new VBox(2);

        Label name = new Label(req.getSenderName());
        name.getStyleClass().add("contact-name");

        Label phone = new Label(req.getSenderPhone());
        phone.getStyleClass().add("contact-message");

        info.getChildren().addAll(name, phone);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button accept = new Button("✓");
        accept.getStyleClass().add("icon-accept");

        Button reject = new Button("✗");
        reject.getStyleClass().add("icon-reject");

        accept.setOnAction(e -> acceptRequest(req));
        reject.setOnAction(e -> rejectRequest(req));

        row.getChildren().addAll(avatar, info, spacer, accept, reject);
        return row;
    }

    private void acceptRequest(IncomingFriendRequestDTO req) {
        try {
            contactClientService.acceptFriendRequest(req.getSenderId(), SessionManager.getCurrentUser().getUserId());
            loadFriendRequests();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void rejectRequest(IncomingFriendRequestDTO req) {
        try {
            contactClientService.rejectFriendRequest(req.getSenderId(), SessionManager.getCurrentUser().getUserId());
            loadFriendRequests();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAttachFile() {
        // TODO: Implement file picker and upload logic
        System.out.println("Attach file clicked");
    }

    @FXML
    private void handleFormatOptions() {
        // TODO: Implement format/emoji picker
        System.out.println("Format options clicked");
    }

    /* ===================== PROFILE VIEW ===================== */
    @FXML
    private void handleSelectedProfileInfo() {

        ProfilePanelService profilePanelService = new ProfilePanelService(
                selectedContact,
                profilePanel,
                profileAvatar,
                profileName,
                profileStatus,
                profilePhone,
                profileAbout
        );

        if (selectedContact == null) return;

        if (!profilePanel.isVisible()) {
            profilePanelService.populateProfileInfo();
            profilePanelService.showProfilePanel();
        } else {
            profilePanelService.hideProfilePanel();
        }
    }

    @FXML
    private void handleCloseProfile() {
        ProfilePanelService profilePanelService = new ProfilePanelService(
                selectedContact,
                profilePanel,
                profileAvatar,
                profileName,
                profileStatus,
                profilePhone,
                profileAbout
        );

        profilePanelService.hideProfilePanel();
    }

    /* ===================== EMPTY STATES ===================== */
    private void showEmptyState() {
        contactList.getChildren().clear();
        messageList.getChildren().clear();

        // Empty state for contact list
        VBox emptyContactState = EmptyStates.createEmptyContactState(e -> HandleAddContact());
        contactList.getChildren().add(emptyContactState);

        // Empty state for chat area
        VBox emptyChatState = EmptyStates.createEmptyChatState();
        messageList.getChildren().add(emptyChatState);

        // Clear chat header
        chatHeaderName.setText("No Contact Selected");
        chatHeaderStatus.setText("");
        chatHeader.setVisible(false);
        chatHeader.setManaged(false);

        chatBottom.setVisible(false);
        chatBottom.setManaged(false);
    }

    public void showEmptyConversationState(ChatContactDTO contact) {
        hideEmptyConversationState();

        emptyConversationState = new VBox(16);
        emptyConversationState.setAlignment(Pos.CENTER);
        emptyConversationState.setPadding(new Insets(80, 40, 80, 40));

        // Avatar
        Label avatar = new Label(contact.getUser().getUserName().substring(0, 1).toUpperCase());
        avatar.getStyleClass().add("avatar-large");
        avatar.setMinSize(80, 80);
        avatar.setAlignment(Pos.CENTER);
        avatar.getStyleClass().add("empty-avatar");

        // Name
        Label name = new Label(contact.getUser().getUserName());
        name.getStyleClass().add("empty-chat-title");

        // Status
        Label status = new Label(ChatStatusUtil.getStatusText(contact.getUser()));
        status.getStyleClass().add("empty-status");

        // Message
        Label message = new Label("No messages yet. Start the conversation!");
        message.getStyleClass().add("empty-message");
        message.setWrapText(true);
        message.setMaxWidth(250);

        emptyConversationState.getChildren()
                .addAll(avatar, name, status, message);

        messageList.getChildren().add(emptyConversationState);
    }

    public void hideEmptyConversationState() {
        if (emptyConversationState != null) {
            messageList.getChildren().remove(emptyConversationState);
            emptyConversationState = null;
        }
    }


}