package com.iti.jets.client.controller;

import com.iti.jets.client.service.ContactClientService;
import com.iti.jets.client.util.PopupWindowFactory;
import com.iti.jets.client.util.SessionManager;
import com.iti.jets.client.util.ViewManager;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
import com.iti.jets.common.dto.response.ChatContactDTO;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.rmi.RemoteException;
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

    private String selectedContact = "Sarah Miller";
    private final List<ChatContactDTO> contacts = new ArrayList<>();

    private final ContactClientService clientService = new ContactClientService();

    @FXML
    private void initialize() {
        // Map each status to its color
        configureStatusItem("Available", Color.GREEN);
        configureStatusItem("Busy", Color.RED);
        configureStatusItem("Away", Color.ORANGE);
        configureStatusItem("Appear Offline", Color.GRAY);

        // Settings & Sign Out → no color change, just action
        statusMenuButton.getItems().stream()
                .filter(item -> "Settings".equals(item.getText()))
                .findFirst()
                .ifPresent(item -> item.setOnAction(e -> System.out.println("Open Settings")));

        statusMenuButton.getItems().stream()
                .filter(item -> "Sign Out".equals(item.getText()))
                .findFirst()
                .ifPresent(item -> item.setOnAction(e -> System.out.println("Signing out...")));

        loadContactsFromServer();

//        loadMessages();
//        selectContact(contacts.get(0));
    }

    private void configureStatusItem(String statusText, Color color) {
        statusMenuButton.getItems().stream()
                .filter(item -> statusText.equals(item.getText()))
                .findFirst()
                .ifPresent(item -> item.setOnAction(event -> {
                    // Update displayed text
                    statusMenuButton.setText(statusText);

                    // Update the dot color on the button
                    statusCircle.setFill(color);

                    // Optional: do something else (update backend status, etc.)
                    System.out.println("Status changed to: " + statusText);
                }));
    }

    private void loadContactsFromServer() {

        contacts.clear();

        try {
            BaseResponseWithListData<ChatContactDTO> response =
                    clientService.getContactList(SessionManager.getCurrentUser().getUserId());

            if (!response.isSuccess())
                return;

            contacts.addAll(response.getData());


            refreshContactListUI();

//            if (!contacts.isEmpty()) {
//                selectContact(contacts.get(0));
//            }

        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    private void refreshContactListUI() {
        contactList.getChildren().clear();

        for (ChatContactDTO contact : contacts) {
            contactList.getChildren().add(createContactItem(contact));
        }
    }


    private HBox createContactItem(ChatContactDTO contact) {
        HBox item = new HBox(12);
        item.setAlignment(Pos.CENTER_LEFT);
        item.setPadding(new Insets(12));
        item.getStyleClass().add("contact-item");

        // Avatar with status
        VBox avatarBox = new VBox();
        avatarBox.setAlignment(Pos.CENTER);

        Label avatar = new Label(contact.getUserName().substring(0, 1));
        avatar.getStyleClass().add("avatar");
        avatar.setMinSize(40, 40);
        avatar.setMaxSize(40, 40);
        avatar.setAlignment(Pos.CENTER);

        Circle statusDot = new Circle(5);
        statusDot.getStyleClass().add("status-" + contact.getUserStatus());

        avatarBox.getChildren().addAll(avatar);

        // Contact info
        VBox info = new VBox(2);
        HBox.setHgrow(info, Priority.ALWAYS);

        HBox nameRow = new HBox();
        nameRow.setAlignment(Pos.CENTER_LEFT);
        Label name = new Label(contact.getUserName());
        name.getStyleClass().add("contact-name");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
//        Label time = new Label(contact.time);
//        time.getStyleClass().add("contact-time");
//        nameRow.getChildren().addAll(name, spacer, time);

        HBox messageRow = new HBox(6);
        messageRow.setAlignment(Pos.CENTER_LEFT);
        Circle statusIndicator = new Circle(4);
        statusIndicator.getStyleClass().add("status-" + contact.getUserStatus());
//        Label lastMessage = new Label(contact.lastMessage);
//        lastMessage.getStyleClass().add("contact-message");
//        messageRow.getChildren().addAll(statusIndicator, lastMessage);

        info.getChildren().addAll(nameRow, messageRow);
        item.getChildren().addAll(avatarBox, info);

        item.setOnMouseClicked(e -> selectContact(contact));

        return item;
    }

    private void selectContact(ChatContactDTO contact) {

        chatHeaderName.setText(contact.getUserName());
        chatHeaderStatus.setText(capitalize(contact.getUserStatus()));

        profileName.setText(contact.getUserName());
        profileStatus.setText(capitalize(contact.getUserStatus()));
        profilePhone.setText(contact.getPhoneNumber());
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return "";
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }

    private void loadMessages() {
        messageList.getChildren().clear();

        // Sample messages
        addMessage("Hey! Did you get a chance to look at the new API documentation I sent over?", false, "4:30 PM");
        addMessage("Hi Sarah. Yes, I just finished reviewing it. The authentication flow looks much more secure now. Great work!", true, "4:35 PM");
        addMessage("Awesome! We're planning to deploy the changes to staging tonight. Also, could you update the frontend client to handle the new token format?", false, "10:40 AM");
        addMessage("Sure thing. I'm updating the auth service module right now. Expect a PR in an hour.", true, "10:45 AM");
    }

    private void addMessage(String text, boolean sent, String time) {
        VBox messageContainer = new VBox(4);
        messageContainer.setMaxWidth(500);

        if (sent) {
            messageContainer.setAlignment(Pos.CENTER_RIGHT);
            messageContainer.getStyleClass().add("message-container-sent");
        } else {
            messageContainer.setAlignment(Pos.CENTER_LEFT);
            messageContainer.getStyleClass().add("message-container-received");
        }

        Label messageLabel = new Label(text);
        messageLabel.setWrapText(true);
        messageLabel.getStyleClass().add(sent ? "message-sent" : "message-received");
        messageLabel.setMaxWidth(450);

        Label timeLabel = new Label(time);
        timeLabel.getStyleClass().add("message-time");

        messageContainer.getChildren().addAll(messageLabel, timeLabel);

        HBox wrapper = new HBox();
        wrapper.setAlignment(sent ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        wrapper.getChildren().add(messageContainer);
        wrapper.setPadding(new Insets(4, 16, 4, 16));

        messageList.getChildren().add(wrapper);
    }

    @FXML
    private void handleSendMessage() {
        String message = messageInput.getText().trim();
        if (!message.isEmpty()) {
            String time = LocalTime.now().format(DateTimeFormatter.ofPattern("h:mm a"));
            addMessage(message, true, time);
            messageInput.clear();

            // Scroll to bottom
            messageScrollPane.setVvalue(1.0);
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

    // Inner class for contact data
    private static class Contact {
        String name, status, lastMessage, time, email, phone;

        Contact(String name, String status, String lastMessage, String time, String email, String phone) {
            this.name = name;
            this.status = status;
            this.lastMessage = lastMessage;
            this.time = time;
            this.email = email;
            this.phone = phone;
        }
    }
}
