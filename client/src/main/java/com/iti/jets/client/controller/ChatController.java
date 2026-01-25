package com.iti.jets.client.controller;

import com.iti.jets.client.network.RmiManager;
import com.iti.jets.client.service.ContactClientService;
import com.iti.jets.client.service.UpdateStatusService;
import com.iti.jets.client.util.AlertFactory;
import com.iti.jets.client.util.PopupWindowFactory;
import com.iti.jets.client.util.SessionManager;
import com.iti.jets.client.util.ViewManager;
import com.iti.jets.common.dto.model.MessageDTO;
import com.iti.jets.common.dto.model.MessageFormatDTO;
import com.iti.jets.common.dto.request.UpdateStatusRequestDTO;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
import com.iti.jets.common.dto.response.ChatContactDTO;
import com.iti.jets.common.dto.response.IncomingFriendRequestDTO;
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
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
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
    private ScrollPane messageScrollPane;
    @FXML
    private TextArea messageInput;
    @FXML
    private Label chatHeaderName;
    @FXML
    private Label chatHeaderStatus;
    @FXML
    private VBox profilePanel;
    @FXML
    private Label profileName;
    @FXML
    private Label profileStatus;
    @FXML
    private Label profileEmail;
    @FXML
    private Label profilePhone;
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

    @FXML
    private void initialize() {
        profilePanel.setVisible(false);
        configureStatusMenu();
        loadCurrentUserData();
        loadContactsFromServer();
        showContacts();
    }

//    @FXML
//    private void initialize() {
//        // Map each status to its color
//        configureStatusItem("Available", Color.GREEN);
//        configureStatusItem("Busy", Color.RED);
//        configureStatusItem("Away", Color.ORANGE);
//        configureStatusItem("Appear Offline", Color.GRAY);
//
//        // Settings & Sign Out → no color change, just action
//        statusMenuButton.getItems().stream()
//                .filter(item -> "Settings".equals(item.getText()))
//                .findFirst()
//                .ifPresent(item -> item.setOnAction(e -> System.out.println("Open Settings")));
//
//        statusMenuButton.getItems().stream()
//                .filter(item -> "Sign Out".equals(item.getText()))
//                .findFirst()
//                .ifPresent(item -> item.setOnAction(e -> System.out.println("Signing out...")));
//
//        setupContacts();
//
//        loadMessages();
//        selectContact(contacts.get(0));
//    }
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
        statusMenuButton.setText(capitalize(status.name().toLowerCase()));
        statusCircle.setFill(mapStatusToColor(status));
    }

    private Color mapStatusToColor(UserStatus status) {
        return switch (status) {
            case AVAILABLE -> Color.GREEN;
            case BUSY -> Color.RED;
            case AWAY -> Color.ORANGE;
            case OFFLINE -> Color.GRAY;
        };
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
                return;
            }

            contacts.addAll(response.getData());
            refreshContactListUI();

            if (!contacts.isEmpty()) {
                selectContact(contacts.get(0));
            }

        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    private void refreshContactListUI() {
        contactList.getChildren().clear();
        contacts.forEach(c -> contactList.getChildren().add(createContactItem(c)));
    }

    private HBox createContactItem(ChatContactDTO contact) {
        HBox root = new HBox(12);
        root.setAlignment(Pos.CENTER_LEFT);
        root.setPadding(new Insets(12));
        root.getStyleClass().add("contact-item");

        Label avatar = createAvatar(contact.getUserName());
        VBox info = createContactInfo(contact);

        root.getChildren().addAll(avatar, info);
        root.setOnMouseClicked(e -> selectContact(contact));

        return root;
    }

    private Label createAvatar(String name) {
        Label avatar = new Label(name.substring(0, 1).toUpperCase());
        avatar.getStyleClass().add("avatar");
        avatar.setMinSize(40, 40);
        avatar.setAlignment(Pos.CENTER);
        return avatar;
    }

    private VBox createContactInfo(ChatContactDTO contact) {
        VBox box = new VBox(2);
        HBox.setHgrow(box, Priority.ALWAYS);

        Label name = new Label(contact.getUserName());
        name.getStyleClass().add("contact-name");

        box.getChildren().add(name);
        return box;
    }

    private void selectContact(ChatContactDTO contact) {
        this.selectedContact = contact;

        chatHeaderName.setText(contact.getUserName());
        chatHeaderStatus.setText(capitalize(contact.getUserStatus()));

//        profileName.setText(contact.getUserName());
//        profileStatus.setText(capitalize(contact.getUserStatus()));
//        profilePhone.setText(contact.getPhoneNumber());

        loadMessagesForContact(contact);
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
                                    contact.getUserId()
                            );

            if (!response.isSuccess() || response.getData() == null) {
                return;
            }

            int currentUserId = SessionManager.getCurrentUser().getUserId();

            for (MessageDTO message : response.getData()) {
                boolean sentByMe = message.getSenderId() == currentUserId;
                addMessage(message, sentByMe);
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

        System.out.println(content);
        System.out.println(messageLabel);

    }


    private String formatTime(LocalDateTime time) {
        if (time == null) return "";
        return time.format(DateTimeFormatter.ofPattern("h:mm a"));
    }


    /* ===================== ACTIONS ===================== */

//    @FXML
//    private void handleSendMessage() {
//        String text = messageInput.getText().trim();
//        if (text.isEmpty() || selectedContact == null) return;
//
//        addMessage(text, true);
//        messageInput.clear();
//
//        // 🔜 send to server
//    }

    @FXML
    private void handleSendMessage() {
//        String text = messageInput.getText().trim();
//        if (text.isEmpty() || selectedContact == null) return;
//
//        // 1. Build MessageDTO
//        MessageDTO message = new MessageDTO();
//        message.setChatId(selectedChatId); // the chat_id for this conversation
//        message.setSenderId(SessionManager.getCurrentUser().getUserId());
//        message.setContent(text);
//        message.setMessageType(MessageType.TEXT);
//
//        // Optional: add formatting
//        MessageFormatDTO format = new MessageFormatDTO();
//        format.setBold(boldToggle.isSelected());
//        format.setItalic(italicToggle.isSelected());
//        format.setFontColor(fontColorPicker.getValue().toString());
//        message.setMessageFormat(format);
//
//        // 2. Optimistically add to UI
//        addMessage(message, true);
//        messageInput.clear();
//
//        // 3. Send to server via RMI
//        new Thread(() -> {
//            try {
//                BaseResponse<MessageDTO> response = RmiManager.getInstance()
//                        .getChatService()
//                        .sendMessage(message);
//
//                if (!response.isSuccess()) {
//                    Platform.runLater(() ->
//                            AlertFactory.showError("Failed to send message: " + response.getMessage())
//                    );
//                }
//            } catch (RemoteException e) {
//                Platform.runLater(() ->
//                        AlertFactory.showError("Connection error: Cannot reach server")
//                );
//            }
//        }).start();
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

    private String capitalize(String s) {
        if (s == null || s.isBlank()) return "";
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }


    private void loadFriendRequests() {
        contactList.getChildren().clear();

        try {
            BaseResponseWithListData<IncomingFriendRequestDTO> response =
                    contactClientService.getIncomingFriendRequests(SessionManager.getCurrentUser().getUserId());

            if (!response.isSuccess() || response.getData() == null) {
                return;
            }

            for (IncomingFriendRequestDTO req : response.getData()) {
                contactList.getChildren().add(createFriendRequestItem(req));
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



}
