package com.iti.jets.client.controller;

import com.iti.jets.client.network.RmiManager;
import com.iti.jets.client.service.ChatService;
import com.iti.jets.client.service.ContactClientService;
import com.iti.jets.client.util.AlertFactory;
import com.iti.jets.client.util.PopupWindowFactory;
import com.iti.jets.client.util.SessionManager;
import com.iti.jets.client.util.ViewManager;
import com.iti.jets.common.dto.model.MessageDTO;
import com.iti.jets.common.dto.model.MessageFormatDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
import com.iti.jets.common.dto.response.ChatContactDTO;
import com.iti.jets.common.dto.response.IncomingFriendRequestDTO;
import com.iti.jets.common.enums.MessageType;
import com.iti.jets.common.enums.UserStatus;
import javafx.animation.TranslateTransition;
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
import javafx.util.Duration;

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
    private VBox emptyConversationState;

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
    private final ChatService chatService = new ChatService();

    private List<IncomingFriendRequestDTO> incomingRequests;

    private final List<ChatContactDTO> contacts = new ArrayList<>();

    private ChatContactDTO selectedContact;
    private int selectedChatId;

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
            messageLabel.setStyle("-fx-text-fill: #9ca3af; -fx-font-style: italic;");
        } else {

            // Truncate long messages
            String displayText = lastMessage.length() > 30
                    ? lastMessage.substring(0, 30) + "..."
                    : lastMessage;

            messageLabel.setText(displayText);

            // Style unseen messages differently
            if (!contact.isLastMessageSeen()) {
                messageLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #0ea5a4;");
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

        loadMessagesForContact(contact);
    }

    private void updateChatHeaderStatus(com.iti.jets.common.dto.model.UserDTO user) {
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

    /* ===================== MESSAGES ===================== */

    private void loadMessagesForContact(ChatContactDTO contact) {
        messageList.getChildren().clear();

        try {
            BaseResponseWithListData<MessageDTO> response =
                    RmiManager.getInstance()
                            .getChatService()
                            .openDirectChat(
                                    SessionManager.getCurrentUser().getUserId(),
                                    contact.getUser().getUserId()
                            );

            if (!response.isSuccess() || response.getData() == null) {
                showEmptyConversationState(contact);
                return;
            }

            int currentUserId = SessionManager.getCurrentUser().getUserId();
            selectedChatId = response.getData().getFirst().getChatId();

            boolean hasMessages = false;
            for (MessageDTO message : response.getData()) {
                if (message.getContent() == null) continue;

                if (!hasMessages) {
                    hideEmptyConversationState();
                    hasMessages = true;
                }
                boolean sentByMe = message.getSenderId() == currentUserId;
                addMessage(message, sentByMe);
            }

            if (!hasMessages) {
                showEmptyConversationState(contact);
            }

            // scroll to bottom after loading all messages
            messageScrollPane.setVvalue(1.0);

        } catch (RemoteException e) {
            AlertFactory.showError("Connection Error: Failed to connect to server");
        }
    }

    private void addMessage(MessageDTO message, boolean sentByMe) {
        VBox bubble = new VBox(4);
        bubble.setMaxWidth(500);
        bubble.setAlignment(sentByMe ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        bubble.getStyleClass().add(
                sentByMe ? "message-container-sent" : "message-container-received"
        );

        String content = message.getContent();

        // Add emoji if exists
        if (message.getMessageFormat() != null && message.getMessageFormat().getEmoji() != null) {
            content = message.getMessageFormat().getEmoji() + " " + content;
        }

        Label messageLabel = new Label(content);
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(450);
        messageLabel.getStyleClass().add(
                sentByMe ? "message-sent" : "message-received"
        );

        // Apply formatting if exists
        if (message.getMessageFormat() != null) {
            MessageFormatDTO format = message.getMessageFormat();
            StringBuilder style = new StringBuilder();

            if (format.getFontFamily() != null) {
                style.append("-fx-font-family: ").append(format.getFontFamily()).append(";");
            }
            if (format.getFontSize() > 0) {
                style.append("-fx-font-size: ").append(format.getFontSize()).append("px;");
            }
            if (format.getFontColor() != null) {
                messageLabel.setTextFill(Color.web(format.getFontColor()));
            }
            if (format.isBold()) {
                style.append("-fx-font-weight: bold;");
            }
            if (format.isItalic()) {
                style.append("-fx-font-style: italic;");
            }
            if (format.isUnderline()) {
                messageLabel.setUnderline(true);
            }

            messageLabel.setStyle(style.toString());

            // Apply background color to bubble
            if (format.getBackgroundColor() != null) {
                bubble.setStyle("-fx-background-color: " + format.getBackgroundColor() + "; -fx-background-radius: 8;");
            }
        }

        Label timeLabel = new Label(formatTime(message.getSentAt()));
        timeLabel.getStyleClass().add("message-time");

        bubble.getChildren().addAll(messageLabel, timeLabel);

        HBox wrapper = new HBox(bubble);
        wrapper.setAlignment(sentByMe ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        wrapper.setPadding(new Insets(4, 16, 4, 16));

        messageList.getChildren().add(wrapper);
    }

    private String formatTime(LocalDateTime time) {
        if (time == null) return "";
        return time.format(DateTimeFormatter.ofPattern("h:mm a"));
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
        emptyState.setStyle("-fx-background-color: transparent;");

        // Icon
        Label icon = new Label("👥");
        icon.setStyle("-fx-font-size: 64px; -fx-text-fill: #337170;");

        // Title
        Label title = new Label("No Contacts Yet");
        title.setStyle("""
                -fx-font-size: 18px;
                -fx-font-weight: bold;
                -fx-text-fill: #1a1a1a;
                """);

        // Subtitle
        Label subtitle = new Label("Start connecting with friends");
        subtitle.setStyle("""
                -fx-font-size: 14px;
                -fx-text-fill: #6b7280;
                -fx-text-alignment: center;
                """);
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
        icon.setStyle("-fx-font-size: 80px; -fx-text-fill:#337170");

        // Title
        Label title = new Label("Welcome to ChatApp");
        title.setStyle("""
                -fx-font-size: 24px;
                -fx-font-weight: bold;
                -fx-text-fill: #1a1a1a;
                """);
        emptyState.getChildren().addAll(icon, title);

        return emptyState;
    }


    private void showEmptyConversationState(ChatContactDTO contact) {
        hideEmptyConversationState();

        emptyConversationState = new VBox(16);
        emptyConversationState.setAlignment(Pos.CENTER);
        emptyConversationState.setPadding(new Insets(80, 40, 80, 40));

        // Avatar
        Label avatar = new Label(contact.getUser().getUserName().substring(0, 1).toUpperCase());
        avatar.getStyleClass().add("avatar-large");
        avatar.setMinSize(80, 80);
        avatar.setAlignment(Pos.CENTER);
        avatar.setStyle("""
                -fx-background-color: #e8f8f8;
                -fx-text-fill: #0ea5a4;
                -fx-font-size: 36px;
                -fx-font-weight: bold;
                -fx-background-radius: 50%;
                """);

        // Name
        Label name = new Label(contact.getUser().getUserName());
        name.setStyle("""
                -fx-font-size: 20px;
                -fx-font-weight: bold;
                -fx-text-fill: #1a1a1a;
                """);

        // Status
        Label status = new Label(getStatusText(contact.getUser()));
        status.setStyle("""
                -fx-font-size: 14px;
                -fx-text-fill: #6b7280;
                """);

        // Message
        Label message = new Label("No messages yet. Start the conversation!");
        message.setStyle("""
                -fx-font-size: 14px;
                -fx-text-fill: #9ca3af;
                -fx-text-alignment: center;
                """);
        message.setWrapText(true);
        message.setMaxWidth(250);

        emptyConversationState.getChildren()
                .addAll(avatar, name, status, message);

        messageList.getChildren().add(emptyConversationState);
    }

    private void hideEmptyConversationState() {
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
//
        // Icon
        Label icon = new Label("✉");
        icon.setStyle("-fx-font-size: 64px; -fx-text-fill: #337170;");

        // Title
        Label title = new Label("No Friend Requests");
        title.setStyle("""
                -fx-font-size: 18px;
                -fx-font-weight: bold;
                -fx-text-fill: #1a1a1a;
                """);

        // Subtitle
        Label subtitle = new Label("You're all caught up!");
        subtitle.setStyle("""
                -fx-font-size: 14px;
                -fx-text-fill: #6b7280;
                -fx-text-alignment: center;
                """);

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
        hideEmptyConversationState();
        addMessage(message, true);
        messageInput.clear();

        // 3. Send to server via RMI
        try {
            System.out.println(message);
            BaseResponse<Void> response = RmiManager.getInstance()
                    .getChatService()
                    .sendMessage(message);

            if (!response.isSuccess()) {
                AlertFactory.showError("Failed to send message: " + response.getMessage());
            }
        } catch (RemoteException e) {
            AlertFactory.showError("Connection error: Cannot reach server");
        }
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
        if (selectedContact == null) return;

        if (!profilePanel.isVisible()) {
            populateProfileInfo();
            showProfilePanel();
        } else {
            hideProfilePanel();
        }
    }

    @FXML
    private void handleCloseProfile() {
        hideProfilePanel();
    }

    private void populateProfileInfo() {
        var user = selectedContact.getUser();

        profileAvatar.setText(
                user.getUserName().substring(0, 1).toUpperCase()
        );

        profileName.setText(user.getUserName());
        profileStatus.setText(user.getUserStatus().toString());
        profilePhone.setText(user.getPhoneNumber());

        profileAbout.setText(
                user.getBio() != null && !user.getBio().isBlank()
                        ? user.getBio()
                        : "No bio available"
        );
    }

    private void showProfilePanel() {
        profilePanel.setManaged(true);
        profilePanel.setVisible(true);

        profilePanel.setTranslateX(280);

        TranslateTransition tt = new TranslateTransition(Duration.millis(250), profilePanel);
        tt.setToX(0);
        tt.play();
    }

    private void hideProfilePanel() {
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