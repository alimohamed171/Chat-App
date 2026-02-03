package com.iti.jets.client.controller.group;

import com.iti.jets.client.controller.home.ChatController;
import com.iti.jets.client.service.group.GroupChatClientService;
import com.iti.jets.client.util.helper.AlertFactory;
import com.iti.jets.client.util.helper.SessionManager;
import com.iti.jets.client.util.ui.ProfilePicUtil;
import com.iti.jets.common.dto.model.GroupChatDTO;
import com.iti.jets.common.dto.model.UserDTO;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.rmi.RemoteException;
import java.util.List;

public class GroupInfoController {

    @FXML
    private Label groupAvatar;

    @FXML
    private Label groupName;

    @FXML
    private Label groupDescription;

    @FXML
    private Label memberCountLabel;

    @FXML
    private VBox memberListContainer;

    @FXML
    private ScrollPane memberScrollPane;

    @FXML
    private Button closeButton;

    @FXML
    private Button editGroupButton;

    @FXML
    private Button leaveGroupButton;

    private GroupChatDTO currentGroup;
    private ChatController chatController;
    private final GroupChatClientService groupChatClientService = new GroupChatClientService();

    public void setGroupData(GroupChatDTO group, ChatController chatController) {
        this.currentGroup = group;
        this.chatController = chatController;
        loadGroupInfo();
        loadGroupMembers();
    }

    @FXML
    private void initialize() {
        memberScrollPane.setFitToWidth(true);
    }

    private void loadGroupInfo() {
        if (currentGroup == null) return;

        // Set group avatar
        Node avatar = ProfilePicUtil.createAvatar(
                currentGroup.getGroupName(),
                currentGroup.getGroupPicture(),
                80
        );
        groupAvatar.setGraphic(avatar);

        // Set group name
        groupName.setText(currentGroup.getGroupName());

        // Set group description
        if (currentGroup.getGroupDescription() != null && !currentGroup.getGroupDescription().isEmpty()) {
            groupDescription.setText(currentGroup.getGroupDescription());
        } else {
            groupDescription.setText("No description");
            groupDescription.setStyle("-fx-text-fill: #9ca3af; -fx-font-style: italic;");
        }

        // Check if current user is admin
        boolean isAdmin = SessionManager.getCurrentUser().getUserId() == currentGroup.getAdminId();
        editGroupButton.setVisible(isAdmin);
        editGroupButton.setManaged(isAdmin);
    }

    private void loadGroupMembers() {
        memberListContainer.getChildren().clear();

        try {
            BaseResponseWithListData<UserDTO> response = groupChatClientService.getGroupMembers(
                    currentGroup.getChatId(),
                    SessionManager.getCurrentUser().getUserId()
            );

            if (!response.isSuccess() || response.getData() == null) {
                AlertFactory.showError("Failed to load group members");
                return;
            }

            List<UserDTO> members = response.getData();
            memberCountLabel.setText(members.size() + " member" + (members.size() > 1 ? "s" : ""));

            for (UserDTO member : members) {
                memberListContainer.getChildren().add(createMemberItem(member));
            }

        } catch (RemoteException e) {
            AlertFactory.showError("Connection error: Cannot reach server");
            e.printStackTrace();
        }
    }

    private HBox createMemberItem(UserDTO member) {
        HBox row = new HBox(12);
        row.setPadding(new Insets(12, 16, 12, 16));
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("member-item");

        Node avatar = ProfilePicUtil.createAvatar(
                member.getUserName(),
                member.getProfilePicturePath()
        );

        VBox info = new VBox(4);

        HBox nameContainer = new HBox(8);
        nameContainer.setAlignment(Pos.CENTER_LEFT);

        Label name = new Label(member.getUserName());
        name.getStyleClass().add("contact-name");

        nameContainer.getChildren().add(name);

        // Show admin badge
        if (member.getUserId() == currentGroup.getAdminId()) {
            Label adminBadge = new Label("ADMIN");
            adminBadge.getStyleClass().add("admin-badge");

            nameContainer.getChildren().add(adminBadge);
        }

        Label phone = new Label(member.getPhoneNumber());
        phone.getStyleClass().add("contact-message");

        info.getChildren().addAll(nameContainer, phone);

        row.getChildren().addAll(avatar, info);

        // Add remove button if current user is admin and member is not admin
        boolean isCurrentUserAdmin = SessionManager.getCurrentUser().getUserId() == currentGroup.getAdminId();
        boolean isMemberAdmin = member.getUserId() == currentGroup.getAdminId();
        boolean isSelf = member.getUserId() == SessionManager.getCurrentUser().getUserId();

        if (isCurrentUserAdmin && !isMemberAdmin && !isSelf) {
            Button removeButton = new Button("Remove");
            removeButton.getStyleClass().add("remove-member-btn");
            removeButton.setOnAction(e -> handleRemoveMember(member));

            HBox spacer = new HBox();
            HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);
            row.getChildren().addAll(spacer, removeButton);
        }

        return row;
    }

    private void handleRemoveMember(UserDTO member) {

        AlertFactory.showInfo("Remove member from group feature coming soon!");

//        if (!confirmed) return;
//
//        try {
//            groupChatClientService.removeGroupMember(
//                    currentGroup.getChatId(),
//                    member.getUserId(),
//                    SessionManager.getCurrentUser().getUserId()
//            );
//
//            AlertFactory.showSuccess("Member removed successfully");
//            loadGroupMembers(); // Reload the list
//
//        } catch (RemoteException e) {
//            AlertFactory.showError("Failed to remove member: " + e.getMessage());
//        }
    }

    @FXML
    private void handleEditGroup() {
        // TODO: Open edit group dialog
        AlertFactory.showInfo("Edit group feature coming soon!");
    }

    @FXML
    private void handleLeaveGroup() {
        boolean isAdmin = SessionManager.getCurrentUser().getUserId() == currentGroup.getAdminId();

        if (isAdmin) {
            AlertFactory.showError("Admin cannot leave the group. Please transfer admin rights first or delete the group.");
            return;
        }

        boolean confirmed = AlertFactory.showConfirmation(
                "Leave Group",
                "Are you sure you want to leave this group?"
        );

        if (!confirmed) return;

        try {
            groupChatClientService.removeGroupMember(
                    currentGroup.getChatId(),
                    SessionManager.getCurrentUser().getUserId(),
                    SessionManager.getCurrentUser().getUserId()
            );

            AlertFactory.showSuccess("You have left the group");

            closeWindow();

            // Refresh the groups list to remove the left group
            if (chatController != null) {
                chatController.removeGroupFromUI(currentGroup.getChatId());
            }

        } catch (RemoteException e) {
            AlertFactory.showError("Failed to leave group: " + e.getMessage());
        }
    }

    @FXML
    private void handleAddMember() {
        // TODO: Open add member dialog
        AlertFactory.showInfo("Add member feature coming soon!");
    }

    @FXML
    private void handleClose() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) closeButton.getScene().getWindow();
        stage.close();
    }
}