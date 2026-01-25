package com.iti.jets.client.controller;

import com.iti.jets.client.service.ContactClientService;
import com.iti.jets.client.service.MessageService;
import com.iti.jets.client.service.ProfilePanelService;
import com.iti.jets.client.util.PopupWindowFactory;
import com.iti.jets.client.util.SessionManager;
import com.iti.jets.client.util.ViewManager;
import com.iti.jets.common.dto.model.MessageDTO;
import com.iti.jets.common.dto.model.UserDTO;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
import com.iti.jets.common.dto.response.ChatContactDTO;
import com.iti.jets.common.dto.response.IncomingFriendRequestDTO;
import com.iti.jets.common.enums.MessageType;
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
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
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


    private boolean showingRequests = false;

    private final ContactClientService contactClientService = new ContactClientService();

    private List<IncomingFriendRequestDTO> incomingRequests;

    private final List<ChatContactDTO> contacts = new ArrayList<>();

    private ChatContactDTO selectedContact;
    private int selectedChatId;
    private VBox emptyConversationState;

    @FXML
    private void initialize() {
        configureStatusMenu();
        showContacts();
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
                }));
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

            System.out.println(response.getData());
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
        VBox avatarContainer = createAvatarWithStatus(contact);

        // Contact info with last message
        VBox info = createContactInfoWithMessage(contact);

        // Time of last message
        Label timeLabel = createTimeLabel(contact.getLastMessageTime());

        root.getChildren().addAll(avatarContainer, info, timeLabel);
        root.setOnMouseClicked(e -> selectContact(contact));

        return root;
    }

    private VBox createAvatarWithStatus(ChatContactDTO contact) {
        VBox container = new VBox();
        container.setAlignment(Pos.CENTER);
        container.setSpacing(0);

        // Avatar
        Label avatar = new Label(contact.getUser().getUserName().substring(0, 1).toUpperCase());
        avatar.getStyleClass().add("avatar");
        avatar.setMinSize(40, 40);
        avatar.setMaxSize(40, 40);
        avatar.setAlignment(Pos.CENTER);

        // Status indicator circle
        Circle statusIndicator = new Circle(6);
        statusIndicator.setStroke(Color.WHITE);
        statusIndicator.setStrokeWidth(2);
        statusIndicator.setFill(getStatusColor(contact.getUser()));
        statusIndicator.setTranslateX(14);
        statusIndicator.setTranslateY(-8);

        container.getChildren().addAll(avatar, statusIndicator);
        return container;
    }

    private Color getStatusColor(com.iti.jets.common.dto.model.UserDTO user) {
        // If user appears offline, always show gray
        if (user.isAppearOffline()) {
            return Color.web("#9ca3af");
        }

        // Otherwise, show actual status
        return switch (user.getUserStatus()) {
            case AVAILABLE -> Color.web("#22c55e"); // Green
            case BUSY -> Color.web("#ef4444");      // Red
            case AWAY -> Color.web("#f59e0b");      // Orange
            case OFFLINE -> Color.web("#9ca3af");   // Gray
        };
    }

    private VBox createContactInfoWithMessage(ChatContactDTO contact) {
        VBox box = new VBox(2);
        HBox.setHgrow(box, Priority.ALWAYS);

        // Contact name
        Label name = new Label(contact.getUser().getUserName());
        name.getStyleClass().add("contact-name");

        // Last message preview
        Label message = createLastMessageLabel(contact);

        box.getChildren().addAll(name, message);
        return box;
    }

    private Label createLastMessageLabel(ChatContactDTO contact) {
        Label messageLabel = new Label();
        messageLabel.getStyleClass().add("contact-message");
        messageLabel.setMaxWidth(200);

        String lastMessage = contact.getLastMessageContent();

        if (lastMessage == null || lastMessage.isEmpty()) {
            messageLabel.setText("No messages yet");
            messageLabel.getStyleClass().add("empty-last-message");
        } else {

            // Truncate long messages
            String displayText = lastMessage.length() > 30
                    ? lastMessage.substring(0, 30) + "..."
                    : lastMessage;

            messageLabel.setText(displayText);

            // Style unseen messages differently
            if (!contact.isLastMessageSeen()) {
                messageLabel.getStyleClass().add("last-message");
            }
        }

        return messageLabel;
    }

    private Label createTimeLabel(LocalDateTime lastMessageTime) {
        Label timeLabel = new Label();
        timeLabel.getStyleClass().add("contact-time");
        timeLabel.setMinWidth(50);
        timeLabel.setAlignment(Pos.CENTER_RIGHT);

        if (lastMessageTime != null) {
            timeLabel.setText(formatMessageTime(lastMessageTime));
        } else {
            timeLabel.setText("");
        }

        return timeLabel;
    }

    private String formatMessageTime(LocalDateTime time) {
        if (time == null) return "";

        LocalDateTime now = LocalDateTime.now();
        long daysBetween = ChronoUnit.DAYS.between(time.toLocalDate(), now.toLocalDate());

        if (daysBetween == 0) {
            // Today - show time
            return time.format(DateTimeFormatter.ofPattern("h:mm a"));
        } else if (daysBetween == 1) {
            // Yesterday
            return "Yesterday";
        } else if (daysBetween < 7) {
            // This week - show day name
            return time.format(DateTimeFormatter.ofPattern("EEE"));
        } else {
            // Older - show date
            return time.format(DateTimeFormatter.ofPattern("MM/dd"));
        }
    }

    private void selectContact(ChatContactDTO contact) {
        if (contact == null) {
            return;
        }

        this.selectedContact = contact;

        chatHeaderName.setText(contact.getUser().getUserName());

        // Update chat header status with color and text
        updateChatHeaderStatus(contact.getUser());

        MessageService messageService = new MessageService(messageList, messageScrollPane);
        selectedChatId = messageService.loadMessagesForContact(contact);
    }

    private void updateChatHeaderStatus(UserDTO user) {
        String statusText;
        String statusColor;

        if (user.isAppearOffline()) {
            statusText = "Offline";
            statusColor = "#9ca3af";
        } else {
            switch (user.getUserStatus()) {
                case AVAILABLE:
                    statusText = "Online";
                    statusColor = "#22c55e";
                    break;
                case BUSY:
                    statusText = "Busy";
                    statusColor = "#ef4444";
                    break;
                case AWAY:
                    statusText = "Away";
                    statusColor = "#f59e0b";
                    break;
                case OFFLINE:
                default:
                    statusText = "Offline";
                    statusColor = "#9ca3af";
                    break;
            }
        }

        chatHeaderStatus.setText(statusText);
        chatHeaderStatus.setStyle("-fx-text-fill: " + statusColor + ";");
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
                showEmptyFriendRequestsState();
                return;
            }

            if (response.getData().isEmpty()) {
                showEmptyFriendRequestsState();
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
        VBox emptyContactState = createEmptyContactState();
        contactList.getChildren().add(emptyContactState);

        // Empty state for chat area
        VBox emptyChatState = createEmptyChatState();
        messageList.getChildren().add(emptyChatState);

        // Clear chat header
        chatHeaderName.setText("No Contact Selected");
        chatHeaderStatus.setText("");
        chatHeader.setVisible(false);
        chatHeader.setManaged(false);

        chatBottom.setVisible(false);
        chatBottom.setManaged(false);
    }

    private VBox createEmptyContactState() {
        VBox emptyState = new VBox(16);
        emptyState.setAlignment(Pos.CENTER);
        emptyState.setPadding(new Insets(40, 20, 40, 20));
        emptyState.getStyleClass().add("empty-state");

        // Icon
        Label icon = new Label("👥");
        icon.getStyleClass().add("friend-icon");

        // Title
        Label title = new Label("No Contacts Yet");
        title.getStyleClass().add("title");

        // Subtitle
        Label subtitle = new Label("Start connecting with friends");
        subtitle.getStyleClass().add("sub-title");
        subtitle.setWrapText(true);
        subtitle.setMaxWidth(200);

        // Add Contact Button
        Button addContactBtn = new Button("Add Your First Contact");
        addContactBtn.getStyleClass().add("btn-primary");
        addContactBtn.setOnAction(e -> HandleAddContact());

        emptyState.getChildren().addAll(icon, title, subtitle, addContactBtn);

        return emptyState;
    }

    private VBox createEmptyChatState() {
        VBox emptyState = new VBox(20);
        emptyState.setAlignment(Pos.CENTER);
        emptyState.setPadding(new Insets(100, 40, 100, 40));

        // Icon
        Label icon = new Label("💬");
        icon.getStyleClass().add("chat-icon");

        // Title
        Label title = new Label("Welcome to ChatApp");
        title.getStyleClass().add("empty-chat-title");
        emptyState.getChildren().addAll(icon, title);

        return emptyState;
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
        Label status = new Label(getStatusText(contact.getUser()));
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

    private void showEmptyFriendRequestsState() {
        contactList.getChildren().clear();

        VBox emptyState = new VBox(16);
        emptyState.setAlignment(Pos.CENTER);
        emptyState.setPadding(new Insets(60, 20, 60, 20));

        // Icon
        Label icon = new Label("✉");
        icon.getStyleClass().add("chat-icon");

        // Title
        Label title = new Label("No Friend Requests");
        title.getStyleClass().add("title");

        // Subtitle
        Label subtitle = new Label("You're all caught up!");
        subtitle.getStyleClass().add("sub-title");

        emptyState.getChildren().addAll(icon, title, subtitle);
        contactList.getChildren().add(emptyState);
    }

    private String getStatusText(com.iti.jets.common.dto.model.UserDTO user) {
        if (user.isAppearOffline()) {
            return "Offline";
        }
        return switch (user.getUserStatus()) {
            case AVAILABLE -> "Online";
            case BUSY -> "Busy";
            case AWAY -> "Away";
            case OFFLINE -> "Offline";
        };
    }
}