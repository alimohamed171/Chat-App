package com.iti.jets.client.util.ui;

import com.iti.jets.common.dto.response.ChatContactDTO;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class ContactItemUtil {
    public static VBox createContactInfoWithMessage(ChatContactDTO contact) {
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

    public static Label createLastMessageLabel(ChatContactDTO contact) {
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

//    public static VBox createAvatarWithStatus(ChatContactDTO contact) {
//        VBox container = new VBox();
//        container.setAlignment(Pos.CENTER);
//        container.setSpacing(0);
//
//        // Avatar
//        Node avatarNode = ProfilePicUtil.createAvatar(contact.getUser().getUserName(), contact.getUser().getProfilePicturePath());
//        avatarNode.setId("avatar-container");
//
//        // Status indicator circle
//        Circle statusIndicator = new Circle(6);
//        statusIndicator.setStroke(Color.WHITE);
//        statusIndicator.setStrokeWidth(2);
//        statusIndicator.setFill(ChatStatusUtil.getStatusColor(contact.getUser()));
//        statusIndicator.setTranslateX(14);
//        statusIndicator.setTranslateY(-8);
//
//        statusIndicator.setId("status-circle");
//        container.getChildren().addAll(avatarNode, statusIndicator);
//        return container;
//    }

    public static VBox createAvatarWithStatus(ChatContactDTO contact) {
        VBox container = new VBox();
        container.setAlignment(Pos.CENTER);

        VBox avatarContainer = new VBox();
        avatarContainer.setId("avatar-container");

        Node avatarNode = ProfilePicUtil.createAvatar(
                contact.getUser().getUserName(),
                contact.getUser().getProfilePicturePath()
        );

        avatarContainer.getChildren().add(avatarNode);

        Circle statusIndicator = new Circle(6);
        statusIndicator.setStroke(Color.WHITE);
        statusIndicator.setStrokeWidth(2);
        statusIndicator.setFill(ChatStatusUtil.getStatusColor(contact.getUser()));
        statusIndicator.setId("status-circle");

        container.getChildren().addAll(avatarContainer, statusIndicator);
        return container;
    }


}
