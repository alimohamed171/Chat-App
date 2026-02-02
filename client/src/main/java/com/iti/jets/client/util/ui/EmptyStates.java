package com.iti.jets.client.util.ui;

import com.iti.jets.common.dto.response.ChatContactDTO;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public final class EmptyStates {


    private static VBox emptyConversationState;
    private static VBox emptyContactState;
    private static VBox emptyGroupState;

    public static void createEmptyContactState(EventHandler<ActionEvent> onAddContact) {
        emptyContactState = new VBox(16);
        emptyContactState.setAlignment(Pos.CENTER);
        emptyContactState.setPadding(new Insets(40, 20, 40, 20));
        emptyContactState.getStyleClass().add("empty-state");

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
        addContactBtn.setOnAction(onAddContact);

        emptyContactState.getChildren().addAll(icon, title, subtitle, addContactBtn);

//        return emptyState;
    }

    public static void showEmptyGroupsState(VBox contactList, VBox messageList, HBox chatHeader, HBox chatBottom, Label chatHeaderName,
                                            Label chatHeaderStatus, EventHandler<ActionEvent> onCreateGroup) {
        contactList.getChildren().clear();

        emptyGroupState = new VBox(16);
        emptyGroupState.setAlignment(Pos.CENTER);
        emptyGroupState.setPadding(new Insets(40));

        Label icon = new Label("👥");
        icon.getStyleClass().add("friend-icon");

        Label title = new Label("No Groups Yet");
        title.getStyleClass().add("title");


        Label subtitle = new Label("Create a group to start chatting with multiple friends");
        subtitle.getStyleClass().add("sub-title");

        Button createBtn = new Button("Create Group");
        createBtn.getStyleClass().add("btn-primary");
        createBtn.setOnAction(onCreateGroup);

        emptyGroupState.getChildren().addAll(icon, title, subtitle, createBtn);
        contactList.getChildren().add(emptyGroupState);

        chatHeader.setVisible(false);
        chatHeader.setManaged(false);
        chatBottom.setVisible(false);
        chatBottom.setManaged(false);
        messageList.getChildren().clear();
    }

    public static VBox createEmptyChatState() {
        VBox emptyState = new VBox(20);
        emptyState.setAlignment(Pos.CENTER);
        emptyState.setPadding(new Insets(100, 40, 100, 40));

        // Icon
        Label icon = new Label("💬");
        icon.getStyleClass().add("chat-icon");

        // Title
        Label title = new Label("Welcome to JetChat");
        title.getStyleClass().add("empty-chat-title");
        emptyState.getChildren().addAll(icon, title);

        return emptyState;
    }

    public static void showEmptySearchState(VBox container, String keyword) {
        container.getChildren().clear();

        Label label = new Label("No results for \"" + keyword + "\"");
        label.getStyleClass().add("empty-search-label");

        VBox box = new VBox(label);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(30));

        container.getChildren().add(box);
    }

    public static void showEmptyFriendRequestsState(VBox contactList) {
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

    public static void showEmptyState(VBox contactList, VBox messageList, HBox chatHeader, HBox chatBottom, Label chatHeaderName,
                                      Label chatHeaderStatus, EventHandler<ActionEvent> onAddContact) {
        contactList.getChildren().clear();
        messageList.getChildren().clear();

        // Empty state for contact list
        EmptyStates.createEmptyContactState(onAddContact);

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

    public static void showEmptyConversationState(ChatContactDTO contact, VBox messageList) {
        hideEmptyState(messageList, null, false);

        emptyConversationState = new VBox(16);
        emptyConversationState.setAlignment(Pos.CENTER);
        emptyConversationState.setPadding(new Insets(80, 40, 80, 40));

        // Avatar
        Node avatar = ProfilePicUtil.createAvatar(
                contact.getUser().getUserName(),
                contact.getUser().getProfilePicturePath(), 80);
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

    public static void showEmptyGroupConversationState(String groupName, VBox messageList) {
        hideEmptyState(messageList, null, true);

        emptyConversationState = new VBox(16);
        emptyConversationState.setAlignment(Pos.CENTER);
        emptyConversationState.setPadding(new Insets(80, 40, 80, 40));

        // Name
        Label title = new Label("Start the conversation!");
        title.getStyleClass().add("empty-chat-title");


        // Message
        Label message = new Label("Be the first to send a message in " + groupName);
        message.getStyleClass().add("empty-message");
        message.setWrapText(true);
        message.setMaxWidth(250);

        emptyConversationState.getChildren()
                .addAll(title, message);

        messageList.getChildren().add(emptyConversationState);
    }

    public static void hideEmptyState(VBox messageList, VBox contactList, boolean isGroup) {
        if (messageList != null) {
            if (emptyConversationState != null) {
                messageList.getChildren().remove(emptyConversationState);
                emptyConversationState = null;
            }
        } else if (contactList != null) {
            if (isGroup) {
                if (emptyGroupState != null) {
                    contactList.getChildren().remove(emptyGroupState);
                    emptyGroupState = null;
                }
            } else if (emptyContactState != null) {
                contactList.getChildren().remove(emptyContactState);
                emptyContactState = null;
            }
        }

    }
}