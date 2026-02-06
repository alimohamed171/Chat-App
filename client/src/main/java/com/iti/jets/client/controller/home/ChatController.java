package com.iti.jets.client.controller.home;

import com.iti.jets.client.controller.contact.CreateCategoryController;
import com.iti.jets.client.controller.group.GroupInfoController;
import com.iti.jets.client.network.ClientCallback;
import com.iti.jets.client.network.RmiManager;
import com.iti.jets.client.service.chat.EmojiService;
import com.iti.jets.client.service.chat.MessageService;
import com.iti.jets.client.service.contact.ContactClientService;
import com.iti.jets.client.service.group.GroupChatClientService;
import com.iti.jets.client.service.group.GroupMessageService;
import com.iti.jets.client.service.profile.ProfilePanelService;
import com.iti.jets.client.service.profile.UpdateStatusService;
import com.iti.jets.client.util.helper.*;
import com.iti.jets.client.util.ui.*;
import com.iti.jets.common.dto.model.GroupChatDTO;
import com.iti.jets.common.dto.model.MessageDTO;
import com.iti.jets.common.dto.model.NotificationDTO;
import com.iti.jets.common.dto.request.UpdateUserDataRequestDTO;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
import com.iti.jets.common.dto.response.ChatContactDTO;
import com.iti.jets.common.dto.response.IncomingFriendRequestDTO;
import com.iti.jets.common.enums.MessageType;
import com.iti.jets.common.enums.UserStatus;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.rmi.RemoteException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ChatController {

    @FXML
    private MenuButton statusMenuButton;
    @FXML
    private Circle statusCircle;
    @FXML
    private VBox contactList;
    @FXML
    public VBox messageList;
    @FXML
    private VBox profilePanel;

    @FXML
    public HBox chatHeader;
    @FXML
    public HBox chatBottom;

    @FXML
    private Button sendMessageButton;

    @FXML
    public ScrollPane messageScrollPane;
    @FXML
    private TextArea messageInput;

    @FXML
    private Label chatHeaderAvatar;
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
    private Label profileEmail;
    @FXML
    private Label profileCountry;
    @FXML
    private Label profileGender;
    @FXML
    private Label profileDateOfBirth;

    @FXML
    private Button contactsTabButton;
    @FXML
    private Button groupsTabButton;
    @FXML
    private Button requestsTabButton;
    @FXML
    private Label userNameLabel;

    @FXML
    private TextField searchBox;

    @FXML
    private StackPane userAvatarContainer;

    @FXML
    private MenuButton categoryFilterMenu;

    public String currentView = "contacts"; // "contacts", "groups", "requests"

    private final ContactClientService contactClientService = new ContactClientService();
    private final GroupChatClientService groupChatClientService = new GroupChatClientService();
    private final UpdateStatusService updateStatusService = new UpdateStatusService();

    private final List<ChatContactDTO> contacts = new ArrayList<>();
    private final List<GroupChatDTO> groups = new ArrayList<>();
    private final List<ChatContactDTO> filteredContacts = new ArrayList<>();
    private final List<GroupChatDTO> filteredGroups = new ArrayList<>();

    public ChatContactDTO selectedContact;
    public GroupChatDTO selectedGroup;
    private int selectedChatId;
    private boolean isGroupChat = false;

    @FXML
    private void initialize() {
        configureStatusMenu();
        setupUserDataBinding();
        setupSearch();
        setupSendButton();
        setupMessageInputKeyHandling();
        showContacts();
        setupNotificationBadge();
        try {
            ClientCallback callback = ClientCallback.getInstance();
            callback.setChatController(this);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        messageList.heightProperty().addListener((obs, oldVal, newVal) -> {
            messageScrollPane.setVvalue(1.0);
        });
    }

    /* ===================== Setup Configurations ===================== */
    private void configureStatusMenu() {
        bindStatus("Available", Color.GREEN);
        bindStatus("Busy", Color.RED);
        bindStatus("Away", Color.ORANGE);
        bindStatus("Appear Offline", Color.GRAY);

        bindMenuAction("Settings", this::handleOpenSettings);
        bindMenuAction("Sign Out", this::handleLogout);
    }

    private void setupUserDataBinding() {
        // Listen for changes to current user
        SessionManager.currentUserProperty().addListener((obs, oldUser, newUser) -> {
            if (newUser != null) {
                loadCurrentUserData();
            }
        });

        // Load initial data
        loadCurrentUserData();
    }

    private void setupSearch() {
        searchBox.textProperty().addListener((obs, oldText, newText) -> {
            if (currentView.equals("requests")) return;

            if (currentView.equals("contacts")) {
                filterContacts(newText);
            } else if (currentView.equals("groups")) {
                filterGroups(newText);
            }
        });
    }

    private void setupSendButton() {
        sendMessageButton.disableProperty().bind(
                Bindings.createBooleanBinding(
                        () -> messageInput.getText().trim().isEmpty(),
                        messageInput.textProperty()
                )
        );
    }

    private void setupMessageInputKeyHandling() {
        messageInput.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, event -> {

            if (event.getCode() == javafx.scene.input.KeyCode.ENTER) {

                if (event.isShiftDown()) {
                    // SHIFT + ENTER → new line (default behavior)
                    messageInput.appendText("\n");
                    return;
                }

                // ENTER only → send message
                event.consume(); // stop newline from being added
                handleSendMessage();
            }
        });
    }

    private void loadCurrentUserData() {
        var user = SessionManager.getCurrentUser();
        if (user == null) return;

        userNameLabel.setText(user.getUserName());

        Node avatar = ProfilePicUtil.createAvatar(user.getUserName(), user.getProfilePicturePath());

        userAvatarContainer.getChildren().clear();
        userAvatarContainer.getChildren().add(avatar);
        StackPane.setAlignment(avatar, Pos.CENTER);

        UserStatus status = user.getUserStatus();
        statusMenuButton.setText(Helper.capitalize(status.name().toLowerCase()));
        statusCircle.setFill(ChatStatusUtil.mapStatusToColor(status));
    }

    private void setupNotificationBadge() {
        try {
            BaseResponseWithListData<NotificationDTO> res = RmiManager.getInstance()
                    .getNotificationServiceService()
                    .getNotifications(SessionManager.getCurrentUser().getUserId());

            if (res.isSuccess()) {
                if (!res.getData().isEmpty()) {
                    notificationBadge.setVisible(true);
                } else {
                    notificationBadge.setVisible(false);
                }
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    /* ===================== TAB SWITCHING ===================== */
    @FXML
    private void showContacts() {
        currentView = "contacts";
        isGroupChat = false;

        contactsTabButton.getStyleClass().setAll("tab-active");
        groupsTabButton.getStyleClass().setAll("tab-inactive");
        requestsTabButton.getStyleClass().setAll("tab-inactive");

        if (!chatHeader.isVisible()) {
            chatHeader.setVisible(true);
            chatHeader.setManaged(true);

            chatBottom.setVisible(true);
            chatBottom.setManaged(true);
            messageScrollPane.setVisible(true);
        }

        loadContactsFromServer();
    }

    @FXML
    public void showGroups() {
        currentView = "groups";
        isGroupChat = true;

        contactsTabButton.getStyleClass().setAll("tab-inactive");
        groupsTabButton.getStyleClass().setAll("tab-active");
        requestsTabButton.getStyleClass().setAll("tab-inactive");

        if (!chatHeader.isVisible()) {
            chatHeader.setVisible(true);
            chatHeader.setManaged(true);

            chatBottom.setVisible(true);
            chatBottom.setManaged(true);
            messageScrollPane.setVisible(true);
        }

        loadGroupsFromServer();
    }

    @FXML
    private void showFriendRequests() {
        currentView = "requests";
        isGroupChat = false;

        contactsTabButton.getStyleClass().setAll("tab-inactive");
        groupsTabButton.getStyleClass().setAll("tab-inactive");
        requestsTabButton.getStyleClass().setAll("tab-active");

        if (chatHeader.isVisible()) {
            chatHeader.setVisible(false);
            chatHeader.setManaged(false);

            chatBottom.setVisible(false);
            chatBottom.setManaged(false);
            messageScrollPane.setVisible(false);
        }

        loadFriendRequests();
    }

    private void handleOpenSettings() {
        try {
            PopupWindowFactory.showPopUpWindow("Settings", "/fxml/settings-view.fxml");
        } catch (RuntimeException e) {
            AlertFactory.showError("Failed to open Settings: " + e.getMessage());
            e.printStackTrace();
        }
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
                EmptyStates.showEmptyState(contactList, messageList, chatHeader, chatBottom, chatHeaderName,
                        chatHeaderStatus, e -> handleAddContact());
                return;
            }

            contacts.addAll(response.getData());

            if (contacts.isEmpty()) {
                EmptyStates.showEmptyState(contactList, messageList, chatHeader, chatBottom, chatHeaderName,
                        chatHeaderStatus, e -> handleAddContact());
            } else {
                refreshContactListUI(contacts);
                initializeCategoryDropdown();
                selectContact(contacts.getFirst());
            }

        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    private void refreshContactListUI(List<ChatContactDTO> categoryList) {
        contactList.getChildren().clear();
        categoryList.forEach(c -> contactList.getChildren().add(createContactItem(c)));
        chatHeader.setVisible(true);
        chatHeader.setManaged(true);

        chatBottom.setVisible(true);
        chatBottom.setManaged(true);

        currentView = "contacts";
        isGroupChat = false;

        contactsTabButton.getStyleClass().setAll("tab-active");
        groupsTabButton.getStyleClass().setAll("tab-inactive");
        requestsTabButton.getStyleClass().setAll("tab-inactive");
    }

    private HBox createContactItem(ChatContactDTO contact) {
        HBox root = new HBox(12);
        root.setAlignment(Pos.CENTER_LEFT);
        root.setPadding(new Insets(12));
        root.getStyleClass().add("contact-item");

        root.setUserData(contact.getUser().getUserId());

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

    private void initializeCategoryDropdown() {
        categoryFilterMenu.getItems().clear();

        CheckMenuItem allItem = new CheckMenuItem("All Categories");
        allItem.setSelected(true);
        allItem.setOnAction(e -> {
            resetDropdownSelection(allItem);
            refreshContactListUI(contacts); // Show everything
        });
        categoryFilterMenu.getItems().add(allItem);

        Set<String> uniqueCategories = contacts.stream()
                .map(ChatContactDTO::getCategory)
                .filter(cat -> cat != null && !cat.isBlank())
                .collect(Collectors.toSet());

        for (String category : uniqueCategories) {
            CheckMenuItem categoryItem = new CheckMenuItem(category);
            categoryItem.setOnAction(e -> {
                resetDropdownSelection(categoryItem);
                List<ChatContactDTO> filtered = contacts.stream()
                        .filter(c -> category.equals(c.getCategory())).toList();
                refreshContactListUI(filtered);
            });
            categoryFilterMenu.getItems().add(categoryItem);
        }

        categoryFilterMenu.getItems().add(new SeparatorMenuItem());
        MenuItem createNew = new MenuItem("+ Create New Category");
        createNew.setOnAction(e -> handleCreateCategory());
        categoryFilterMenu.getItems().add(createNew);
    }

    private void resetDropdownSelection(CheckMenuItem selectedItem) {
        categoryFilterMenu.getItems().forEach(item -> {
            if (item instanceof CheckMenuItem && item != selectedItem) {
                ((CheckMenuItem) item).setSelected(false);
            }
        });
        categoryFilterMenu.setText(selectedItem.getText());
    }

    private void handleCreateCategory() {

        PopupWindowFactory.showPopUpWindow("Create New Category",
                "/fxml/create-category.fxml", (CreateCategoryController controller) -> {
                    controller.setParentController(this);
                });
    }

    public void updateContactsCategory(List<Integer> contactIds, String CategoryName) {
        for (ChatContactDTO contact : this.contacts) {
            if (contactIds.contains(contact.getUser().getUserId())) {
                contact.setCategory(CategoryName);
            }
        }
        initializeCategoryDropdown();
        refreshContactListUI(this.contacts);
    }

    private void selectContact(ChatContactDTO contact) {
        if (contact == null) {
            return;
        }

        // Close any open tabs for the previous profile
        handleCloseProfile();

        this.selectedContact = contact;
        this.selectedGroup = null;
        this.isGroupChat = false;

        chatHeaderAvatar.setGraphic(ProfilePicUtil.createAvatar(contact.getUser().getUserName(),
                contact.getUser().getProfilePicturePath()));
        chatHeaderName.setText(contact.getUser().getUserName());

        // Update chat header status with color and text
        ChatStatusUtil.updateChatHeaderStatus(chatHeaderStatus, contact.getUser());

        MessageService messageService = new MessageService(messageList, messageScrollPane);
        selectedChatId = messageService.loadMessagesForContact(contact);
    }

    /* ===================== GROUPS ===================== */
    public void loadGroupsFromServer() {
        groups.clear();

        try {
            BaseResponseWithListData<GroupChatDTO> response =
                    groupChatClientService.getUserGroups(SessionManager.getCurrentUser().getUserId());


            if (!response.isSuccess() || response.getData() == null) {
                EmptyStates.showEmptyGroupsState(contactList, messageList, chatHeader, chatBottom, chatHeaderName,
                        chatHeaderStatus, e -> handleCreateGroup());
                return;
            }

            groups.addAll(response.getData());

            if (groups.isEmpty()) {
                EmptyStates.showEmptyGroupsState(contactList, messageList, chatHeader, chatBottom, chatHeaderName,
                        chatHeaderStatus, e -> handleCreateGroup());
            } else {
                refreshGroupListUI();
                selectGroup(groups.getFirst());
            }

        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    private void refreshGroupListUI() {
        contactList.getChildren().clear();
        groups.forEach(g -> contactList.getChildren().add(createGroupItem(g)));
        chatHeader.setVisible(true);
        chatHeader.setManaged(true);
        chatBottom.setVisible(true);
        chatBottom.setManaged(true);
    }

    private HBox createGroupItem(GroupChatDTO group) {

        HBox root = new HBox(12);
        root.setAlignment(Pos.CENTER_LEFT);
        root.setPadding(new Insets(12));
        root.getStyleClass().add("contact-item");
        root.setUserData(group.getChatId());

        // Avatar
        Node avatar = ProfilePicUtil.createAvatar(
                group.getGroupName(),
                group.getGroupPicture()
        );

        // Left content (name + message)
        VBox info = new VBox(4);
        info.setAlignment(Pos.CENTER_LEFT);

        Label name = new Label(group.getGroupName());
        name.getStyleClass().add("contact-name");

        Label message = ContactItemUtil.createLastMessageLabel(
                group.getLastMessageContent()
        );
        message.getStyleClass().add("contact-message");

        info.getChildren().addAll(name, message);

        // Spacer pushes time to the far right
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Time label (right side)
        Label timeLabel = TimeUtil.createTimeLabel(group.getLastMessageTime());
        timeLabel.getStyleClass().add("contact-time");
        timeLabel.setAlignment(Pos.TOP_RIGHT);

        root.getChildren().addAll(avatar, info, spacer, timeLabel);

        root.setOnMouseClicked(e -> selectGroup(group));

        return root;
    }

    private void selectGroup(GroupChatDTO group) {
        if (group == null) return;

        handleCloseProfile();

        this.selectedGroup = group;
        this.selectedContact = null;
        this.isGroupChat = true;

        chatHeaderAvatar.setGraphic(ProfilePicUtil.createAvatar(group.getGroupName(), group.getGroupPicture()));
        chatHeaderName.setText(group.getGroupName());
//        chatHeaderStatus.setText(group.getGroupDescription() != null ? group.getGroupDescription() : "Group chat");
        chatHeaderStatus.setText("Group chat");


        GroupMessageService groupMessageService = new GroupMessageService(messageList, messageScrollPane);
        selectedChatId = groupMessageService.loadMessagesForGroup(group);
    }


    /* ========================= SEARCH BAR ============================*/
    private void filterContacts(String keyword) {
        contactList.getChildren().clear();

        if (keyword == null || keyword.trim().isEmpty()) {
            // Show all contacts
            contacts.forEach(c -> contactList.getChildren().add(createContactItem(c)));
            return;
        }

        String lowerKeyword = keyword.toLowerCase();

        filteredContacts.clear();

        contacts.stream()
                .filter(c -> c.getUser().getUserName() != null &&
                        c.getUser().getUserName().toLowerCase().contains(lowerKeyword))
                .forEach(filteredContacts::add);

        if (filteredContacts.isEmpty()) {
            EmptyStates.showEmptySearchState(contactList, keyword);
        } else {
            filteredContacts.forEach(c -> contactList.getChildren().add(createContactItem(c)));
        }
    }

    private void filterGroups(String keyword) {
        contactList.getChildren().clear();

        if (keyword == null || keyword.trim().isEmpty()) {
            groups.forEach(g -> contactList.getChildren().add(createGroupItem(g)));
            return;
        }

        String lowerKeyword = keyword.toLowerCase();
        filteredGroups.clear();

        groups.stream()
                .filter(g -> g.getGroupName() != null &&
                        g.getGroupName().toLowerCase().contains(lowerKeyword))
                .forEach(filteredGroups::add);

        if (filteredGroups.isEmpty()) {
            EmptyStates.showEmptySearchState(contactList, keyword);
        } else {
            filteredGroups.forEach(g -> contactList.getChildren().add(createGroupItem(g)));
        }
    }

    /* ===================== ACTIONS ===================== */
    @FXML
    private void handleSendMessage() {
        String text = messageInput.getText().trim();
        if (text.isEmpty() || selectedChatId == -1) return;

        // Build MessageDTO
        MessageDTO message = new MessageDTO();
        message.setChatId(selectedChatId);
        message.setSenderId(SessionManager.getCurrentUser().getUserId());
        message.setContent(text);
        message.setMessageType(MessageType.TEXT);
        message.setSentAt(LocalDateTime.now());
        message.setSender(SessionManager.getCurrentUser());

        if (isGroupChat && selectedGroup != null) {
            // Send group message
            GroupMessageService groupMessageService = new GroupMessageService(messageList, messageScrollPane);
            EmptyStates.hideEmptyState(messageList, null, false);
            groupMessageService.addGroupMessage(message, true);
            messageInput.clear();
            groupMessageService.performSendingGroupMessage(message);
        } else if (!isGroupChat && selectedContact != null) {
            // Send direct message
            MessageService messageService = new MessageService(messageList, messageScrollPane);
            EmptyStates.hideEmptyState(messageList, null, false);
            messageService.addMessage(message, true);
            messageInput.clear();
            messageService.performSendingMessage(message);
        }

        if (selectedContact != null)
            updateLastMessageUI(
                    selectedContact.getUser().getUserId(),
                    message.getContent(),
                    message.getSentAt(),
                    true,
                    false,
                    selectedChatId
            );

        if (selectedGroup != null)
            updateLastMessageUI(
                    selectedGroup.getAdminId(),
                    message.getContent(),
                    message.getSentAt(),
                    true,
                    true,
                    selectedChatId
            );

        messageScrollPane.setVvalue(messageScrollPane.getVmax());
    }

    @FXML
    private void handleCreateGroup() {
        try {
            PopupWindowFactory.showPopUpWindow("Create Group Chat", "/fxml/create-group-chat-view.fxml");
            // Refresh groups after popup closes
            showGroups();
        } catch (RuntimeException e) {
            AlertFactory.showError("Failed to open Create Group window: " + e.getMessage());
        }
    }

    @FXML
    private void handleLogout() {
        try {
            updateStatusService.updateStatus(UserStatus.OFFLINE);
            try {
                DestroySessionService.destroySession(Integer.parseInt(GlobalPreferences.getSession()));
            } catch (NumberFormatException e) {
                System.out.println("No session found");
            }
            GlobalPreferences.clearSession();
            GlobalPreferences.clearName();
            ViewManager.getInstance().showLogin();
            ClientCleanup.unregisterClient();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAddContact() {
        try {
            PopupWindowFactory.showPopUpWindow("Add New Contacts", "/fxml/add-contact-view.fxml");
        } catch (RuntimeException e) {
            System.out.println("Failed to load the add contacts pop-up window: " + e.getMessage());
        }
    }

    @FXML
    private void handleFormatOptions(ActionEvent event) {
        EmojiService emojiService = new EmojiService(messageInput);
        emojiService.handleShowEmoji(event);
    }

    public void loadFriendRequests() {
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
        HBox row = new HBox(12);
        row.setPadding(new Insets(10));
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("contact-item");

        Node avatarNode = ProfilePicUtil.createAvatar(req.getSenderName(), req.getProfileImageUrl());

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

        row.getChildren().addAll(avatarNode, info, spacer, accept, reject);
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

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select File to Send");
        File selectedFile = fileChooser.showOpenDialog(null);

        if (selectedFile != null) {
            new Thread(() -> {
                try (InputStream is = new FileInputStream(selectedFile)) {
                    byte[] buffer = new byte[1024 * 1024]; // 1MB chunk size
                    int bytesRead;

                    while ((bytesRead = is.read(buffer)) != -1) {
                        //to handle if the last chunk is smaller than 1MB
                        byte[] actualChunk = (bytesRead == buffer.length) ? buffer : Arrays.copyOf(buffer, bytesRead);
                        //how many bytes remain
                        boolean isLast = (is.available() == 0);

                        RmiManager.getInstance().getChatService().sendFileChunk(selectedChatId, SessionManager.getCurrentUser(), selectedFile.getName(), actualChunk, isLast, false);
                    }

                    //update UI after all chunks are sent
                    Platform.runLater(() -> {
                        MessageDTO fileMessage = new MessageDTO();
                        fileMessage.setChatId(selectedChatId);
                        fileMessage.setSenderId(SessionManager.getCurrentUser().getUserId());
                        fileMessage.setMessageType(MessageType.FILE);
                        fileMessage.setContent(selectedFile.getName());
                        fileMessage.setSentAt(LocalDateTime.now());
                        fileMessage.setSender(SessionManager.getCurrentUser());
                        fileMessage.setFilePath(selectedFile.getAbsolutePath());
                        MessageService messageService = new MessageService(messageList, messageScrollPane);
                        messageService.addFileMessage(fileMessage, true);
                        //scroll to bottom
                        messageScrollPane.setVvalue(1);

                        if (selectedContact != null)
                            updateLastMessageUI(
                                    selectedContact.getUser().getUserId(),
                                    fileMessage.getContent(),
                                    fileMessage.getSentAt(),
                                    true,
                                    false,
                                    selectedChatId
                            );

                        if (selectedGroup != null)
                            updateLastMessageUI(
                                    selectedGroup.getAdminId(),
                                    fileMessage.getContent(),
                                    fileMessage.getSentAt(),
                                    true,
                                    true,
                                    selectedChatId
                            );
                    });

                } catch (IOException e) {
                    AlertFactory.showError("Failed to open/send file: " + e.getMessage());
                }
            }).start();
        }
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
                profileAbout,
                profileEmail,
                profileCountry,
                profileGender,
                profileDateOfBirth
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
                profileAbout,
                profileEmail,
                profileCountry,
                profileGender,
                profileDateOfBirth
        );

        profilePanelService.hideProfilePanel();
    }

    @FXML
    private void extractChatToXml() {
        if (messageList.getChildren().isEmpty() || (messageList.getChildren().size() == 1 && messageList.getChildren().getFirst() instanceof VBox)) {
            AlertFactory.showError("Can't extract empty chat");
            return;
        }

        DirectoryChooser directoryChooser = new DirectoryChooser();
        directoryChooser.setTitle("Choose export folder");

        File directory = directoryChooser.showDialog(
                messageList.getScene().getWindow()
        );

        if (directory == null) {
            return;
        }

        String username = selectedContact.getUser().getUserName();
        List<Node> messageNodes =
                new ArrayList<>(messageList.getChildren());
        Task<Void> exportTask = new Task<>() {
            @Override
            protected Void call() throws Exception {

                DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
                DocumentBuilder builder = factory.newDocumentBuilder();
                Document document = builder.newDocument();

                Element root = document.createElement("chat");
                root.setAttribute("contact", username);
                document.appendChild(root);

                for (Node node : messageNodes) {

                    if (node instanceof HBox hbox && !hbox.getChildren().isEmpty()) {

                        Node bubbleNode = hbox.getChildren().getFirst();

                        if (bubbleNode instanceof VBox bubble
                                && bubble.getChildren().size() >= 2
                                && (bubble.getChildren().get(0) instanceof Label
                                || bubble.getChildren().get(0) instanceof HBox)
                                && bubble.getChildren().get(1) instanceof Label timeLabel) {

                            boolean sentByMe =
                                    bubble.getStyleClass().contains("message-container-sent");

                            Node dataType = bubble.getChildren().getFirst();
                            boolean isFile = !(dataType instanceof Label);

                            String data = !isFile
                                    ? ((Label) dataType).getText()
                                    : dataType instanceof HBox file
                                    && file.getChildren().size() > 1
                                    && file.getChildren().get(1) instanceof Label fileLabel
                                    ? fileLabel.getText()
                                    : "";

                            String timeText = timeLabel.getText();

                            Element messageEl = document.createElement("message");
                            messageEl.setAttribute("type", isFile ? "file" : "text");
                            messageEl.setAttribute("sender", sentByMe ? "send" : "received");

                            Element contentEl = document.createElement("content");
                            contentEl.setTextContent(data);

                            Element timeEl = document.createElement("time");
                            timeEl.setTextContent(timeText);

                            messageEl.appendChild(contentEl);
                            messageEl.appendChild(timeEl);

                            root.appendChild(messageEl);
                        }
                    }
                }

                TransformerFactory transformerFactory = TransformerFactory.newInstance();
                Transformer transformer = transformerFactory.newTransformer();

                transformer.setOutputProperty(OutputKeys.INDENT, "yes");
                transformer.setOutputProperty(
                        "{http://xml.apache.org/xslt}indent-amount", "4"
                );

                DOMSource source = new DOMSource(document);
                StreamResult result =
                        new StreamResult(new File(directory, username + ".xml"));

                transformer.transform(source, result);

                return null;
            }
        };

        exportTask.setOnSucceeded(e ->
                AlertFactory.showInfo("Chat exported successfully")
        );

        exportTask.setOnFailed(e ->
                AlertFactory.showError("Failed to export chat")
        );

        new Thread(exportTask, "chat-export-thread").start();
    }

    /* ===================== CALLBACK UPDATES ===================== */
    public void addNewContact(ChatContactDTO newContact) {

        // 1. Prevent duplicates
        boolean exists = contacts.stream()
                .anyMatch(c -> c.getUser().getUserId() == newContact.getUser().getUserId());

        if (exists) return;

        // 2. Update data model
        contacts.add(0, newContact);

        // 3. If currently on Friend Requests tab
        if (currentView.equals("requests")) {
            if (contactList.getChildren().isEmpty()) {
                EmptyStates.showEmptyFriendRequestsState(contactList);
            }
            return;
        }

        // 4. Add ONLY the new contact to UI
        HBox contactItem = createContactItem(newContact);
        contactList.getChildren().add(0, contactItem);

        // 5. Hide empty state if visible
        EmptyStates.hideEmptyState(null, contactList, false);
    }

    public void updateUserStatusUI(int userId, UserStatus newStatus) {
        // 1. Sync the data list
        contacts.stream()
                .filter(c -> c.getUser().getUserId() == userId)
                .forEach(c -> c.getUser().setUserStatus(newStatus));

        // 2. Find the HBox that has the matching phone number in its "UserData"
        for (Node node : contactList.getChildren()) {
            if (node instanceof HBox row) {
                // Retrieve the "tag" we put in earlier
                int retrievedUserId = (Integer) row.getUserData();

                if (retrievedUserId == userId) {
                    // We found the right house! Now find the circle inside.
                    Circle circle = (Circle) row.lookup("#status-circle");
                    if (circle != null) {
                        circle.setFill(ChatStatusUtil.mapStatusToColor(newStatus));
                    }

                    // If this is the person the user is currently chatting with, update the header too
                    if (selectedContact != null && selectedContact.getUser().getUserId() == userId) {
                        ChatStatusUtil.updateChatHeaderStatus(chatHeaderStatus, selectedContact.getUser());
                    }
                    break;
                }
            }
        }
    }

    public void updateUserData(UpdateUserDataRequestDTO request) {

        int userId = request.getUserId();

        // Update CONTACT LIST DATA MODEL
        contacts.stream()
                .filter(c -> c.getUser().getUserId() == userId)
                .forEach(c -> {
                    if (request.getDisplayName() != null)
                        c.getUser().setUserName(request.getDisplayName());

                    if (request.getProfilePicturePath() != null)
                        c.getUser().setProfilePicturePath(request.getProfilePicturePath());

                    if (request.getBio() != null)
                        c.getUser().setBio(request.getBio());
                });

        // UPDATE CONTACT LIST UI (status + name + avatar)
        for (Node node : contactList.getChildren()) {
            if (node instanceof HBox row) {
                int rowUserId = (int) row.getUserData();
                if (rowUserId == userId) {

                    // Username label
                    Label nameLabel = (Label) row.lookup(".contact-name");
                    if (nameLabel != null && request.getDisplayName() != null) {
                        nameLabel.setText(request.getDisplayName());
                    }

                    // Avatar
                    VBox avatarBox = (VBox) row.lookup("#avatar-container");
                    if (avatarBox != null && request.getProfilePicturePath() != null) {
                        avatarBox.getChildren().setAll(
                                ProfilePicUtil.createAvatar(
                                        request.getDisplayName(),
                                        request.getProfilePicturePath()
                                )
                        );
                    }

                    break;
                }
            }
        }

        // UPDATE CHAT HEADER (if chatting with this user)
        if (selectedContact != null && selectedContact.getUser().getUserId() == userId) {

            if (request.getDisplayName() != null)
                chatHeaderName.setText(request.getDisplayName());

            if (request.getProfilePicturePath() != null) {
                chatHeaderAvatar.setGraphic(
                        ProfilePicUtil.createAvatar(
                                request.getDisplayName(),
                                request.getProfilePicturePath()
                        )
                );
            }
        }

        // UPDATE PROFILE PANEL (if open)
        if (profilePanel.isVisible()
                && selectedContact != null
                && selectedContact.getUser().getUserId() == userId) {

            profileName.setText(request.getDisplayName());
            profileAbout.setText(request.getBio());

            if (request.getProfilePicturePath() != null) {
                profileAvatar.setGraphic(
                        ProfilePicUtil.createAvatar(
                                request.getDisplayName(),
                                request.getProfilePicturePath(), 80
                        )
                );
            }
        }
    }

    public void addNewGroup(GroupChatDTO newGroup) {
        // Prevent duplicates
        boolean exists = groups.stream()
                .anyMatch(g -> g.getChatId() == newGroup.getChatId());

        if (exists) return;

        // Update data model
        groups.add(0, newGroup);

        // Only update UI if currently on groups tab
        if (currentView.equals("groups")) {
            // Add to UI
            HBox groupItem = createGroupItem(newGroup);
            contactList.getChildren().add(0, groupItem);

            // Hide empty state if visible
            EmptyStates.hideEmptyState(null, contactList, true);

            // If this is the first group, select it and update header
            if (groups.size() == 1) {
                selectGroup(newGroup);
            }
        }
    }

    public void updateLastMessageUI(int userId, String content, LocalDateTime time, boolean seen, boolean isGroup, int chatId) {
        for (Node node : contactList.getChildren()) {

            if (!(node instanceof HBox row)) continue;

            Object data = row.getUserData();
            if (isGroup){
                if (!(data instanceof Integer rowChatId)) continue;

                if (rowChatId != chatId) continue;

            } else{
                if (!(data instanceof Integer rowUserId)) continue;

                if (rowUserId != userId) continue;
            }

            // info box (name + message)
            VBox infoBox = (VBox) row.getChildren().get(1);
            Label messageLabel = (Label) infoBox.getChildren().get(1);

            String text = content.length() > 30
                    ? content.substring(0, 30) + "..."
                    : content;

            messageLabel.setText(text);
            messageLabel.getStyleClass().remove("empty-last-message");
            messageLabel.getStyleClass().remove("last-message");

            if (!seen) {
                messageLabel.getStyleClass().add("last-message");
            }

            // time label
            Label timeLabel = null;
            if (isGroup) {
                timeLabel = (Label) row.getChildren().get(3);

            } else {
                timeLabel = (Label) row.getChildren().get(2);
            }
            timeLabel.setText(TimeUtil.formatMessageTime(time));

            // move to top
            contactList.getChildren().remove(row);
            contactList.getChildren().add(0, row);

            break;
        }
    }

    @FXML
    private void handleShowGroupInfo() {
        if (selectedGroup == null) return;

        PopupWindowFactory.showPopUpWindow(
                "Group Information",
                "/fxml/group-info-view.fxml",
                (GroupInfoController controller) ->
                        controller.setGroupData(selectedGroup, this)
        );
    }

    @FXML
    private void handleInfoAction() {
        if (isGroupChat && selectedGroup != null) {
            handleShowGroupInfo();
        } else if (!isGroupChat && selectedContact != null) {
            handleSelectedProfileInfo();
        }
    }

    @FXML
    public Circle notificationBadge;

    @FXML
    private void handleShowNotifications() {
        PopupWindowFactory.showPopUpWindow(
                "Notifications",
                "/fxml/notifications-view.fxml",
                (Void) -> {
                }

        );

        // Hide badge when opened
        notificationBadge.setVisible(false);
    }
}