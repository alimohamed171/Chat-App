package com.iti.jets.client.controller.home;

import com.iti.jets.client.controller.contact.CreateCategoryController;
import com.iti.jets.client.controller.group.CreateGroupChatController;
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
import com.iti.jets.common.dto.model.UserDTO;
import com.iti.jets.common.dto.request.UpdateUserDataRequestDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
import com.iti.jets.common.dto.response.ChatContactDTO;
import com.iti.jets.common.dto.response.IncomingFriendRequestDTO;
import com.iti.jets.common.enums.MessageType;
import com.iti.jets.common.enums.UserStatus;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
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
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.*;
import java.time.LocalDateTime;
import java.util.*;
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
    @FXML
    public Circle notificationBadge;

    public String currentView = "contacts"; // contacts, groups, requests
    private boolean isGroupChat = false;

    private final ContactClientService contactClientService = new ContactClientService();
    private final GroupChatClientService groupChatClientService = new GroupChatClientService();
    private final UpdateStatusService updateStatusService = new UpdateStatusService();

    // Observable lists for reactive UI
    private final ObservableList<ChatContactDTO> contacts = FXCollections.observableArrayList();
    private final ObservableList<GroupChatDTO> groups = FXCollections.observableArrayList();
    private final ObservableList<IncomingFriendRequestDTO> friendRequests = FXCollections.observableArrayList();

    private final ObservableList<ChatContactDTO> filteredContacts = FXCollections.observableArrayList();
    private final ObservableList<GroupChatDTO> filteredGroups = FXCollections.observableArrayList();

    public ChatContactDTO selectedContact;
    public GroupChatDTO selectedGroup;
    private int selectedChatId;

    private static final Comparator<LocalDateTime> NULL_SAFE_TIME_DESC = Comparator.nullsLast(Comparator.reverseOrder());

    @FXML
    private void initialize() {
        configureStatusMenu();
        setupUserDataBinding();
        setupSearch();
        setupSendButton();
        setupMessageInputKeyHandling();
        setupReactiveContactList();
        setupReactiveGroupList();
        setupReactiveFriendRequestList();
        showContacts();

        try {
            ClientCallback callback = ClientCallback.getInstance();
            callback.setChatController(this);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Auto-scroll message list
        messageList.heightProperty().addListener((obs, oldVal, newVal) -> messageScrollPane.setVvalue(1.0));
    }

    /* ===================== REACTIVE CONTACTS/GROUPS ===================== */
    private void setupReactiveContactList() {
        contacts.addListener((ListChangeListener<ChatContactDTO>) change -> refreshContactListUIFromObservable());
    }

    private void setupReactiveGroupList() {
        groups.addListener((ListChangeListener<GroupChatDTO>) change -> refreshContactListUIFromObservable());
    }

    private void setupReactiveFriendRequestList() {
        friendRequests.addListener((ListChangeListener<IncomingFriendRequestDTO>) change -> refreshFriendRequestsUI());
    }

    /* ===================== STATUS & USER DATA ===================== */
    private void configureStatusMenu() {
        bindStatus("Available", Color.GREEN);
        bindStatus("Busy", Color.RED);
        bindStatus("Away", Color.ORANGE);
        bindStatus("Appear Offline", Color.GRAY);

        bindMenuAction("Settings", this::handleOpenSettings);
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

    private void setupUserDataBinding() {
        SessionManager.currentUserProperty().addListener((obs, oldUser, newUser) -> loadCurrentUserData());
        loadCurrentUserData();
    }

    private void loadCurrentUserData() {
        var user = SessionManager.getCurrentUser();
        if (user == null) return;

        userNameLabel.setText(user.getUserName());
        Node avatar = ProfilePicUtil.createAvatar(user.getUserName(), user.getProfilePicturePath());
        userAvatarContainer.getChildren().setAll(avatar);
        StackPane.setAlignment(avatar, Pos.CENTER);

        statusMenuButton.setText(Helper.capitalize(user.getUserStatus().name().toLowerCase()));
        statusCircle.setFill(ChatStatusUtil.mapStatusToColor(user.getUserStatus()));
    }

    /* ===================== SEARCH ===================== */
    private void setupSearch() {
        searchBox.textProperty().addListener((obs, oldText, newText) -> {
            if (currentView.equals("contacts")) filterContacts(newText);
            else if (currentView.equals("groups")) filterGroups(newText);
        });
    }

    private void filterContacts(String keyword) {
        contactList.getChildren().clear();

        if (keyword == null || keyword.isBlank()) {
            contacts.forEach(c -> contactList.getChildren().add(createContactItem(c)));
            return;
        }

        String lower = keyword.toLowerCase();
        filteredContacts.setAll(contacts.stream()
                .filter(c -> c.getUser().getUserName().toLowerCase().contains(lower))
                .toList());

        if (filteredContacts.isEmpty()) EmptyStates.showEmptySearchState(contactList, keyword);
        else filteredContacts.forEach(c -> contactList.getChildren().add(createContactItem(c)));
    }

    private void filterGroups(String keyword) {
        contactList.getChildren().clear();

        if (keyword == null || keyword.isBlank()) {
            groups.forEach(g -> contactList.getChildren().add(createGroupItem(g)));
            return;
        }

        String lower = keyword.toLowerCase();
        filteredGroups.setAll(groups.stream()
                .filter(g -> g.getGroupName().toLowerCase().contains(lower))
                .toList());

        if (filteredGroups.isEmpty()) EmptyStates.showEmptySearchState(contactList, keyword);
        else filteredGroups.forEach(g -> contactList.getChildren().add(createGroupItem(g)));
    }

    /* ===================== CONTACTS ===================== */
    @FXML
    private void showContacts() {
        showChatSelectionAndView();

        currentView = "contacts";
        isGroupChat = false;
        contactsTabButton.getStyleClass().setAll("tab-active");
        groupsTabButton.getStyleClass().setAll("tab-inactive");
        requestsTabButton.getStyleClass().setAll("tab-inactive");

        sortContactsByLastMessage();

        if (contacts.isEmpty()) loadContactsFromServer();
        else contactList.getChildren().setAll(
                contacts.stream()
                        .map(this::createContactItem)
                        .toList()
        );

        autoSelectFirstContact();
    }

    private void sortContactsByLastMessage() {
        contacts.sort((c1, c2) ->
                NULL_SAFE_TIME_DESC.compare(
                        c1.getLastMessageTime(),
                        c2.getLastMessageTime()
                )
        );
    }

    private void autoSelectFirstContact() {
        if (contacts.isEmpty()) return;

        ChatContactDTO first = contacts.get(0);
        selectContact(first);
    }

    private void showChatSelectionAndView() {
        messageScrollPane.setVisible(true);

        chatHeader.setVisible(true);
        chatHeader.setManaged(true);

        chatBottom.setVisible(true);
        chatBottom.setManaged(true);
    }

    private void loadContactsFromServer() {
        try {
            var response = contactClientService.getContactList(SessionManager.getCurrentUser().getUserId());
            if (!response.isSuccess() || response.getData() == null || response.getData().isEmpty()) {
                EmptyStates.showEmptyState(contactList, messageList, chatHeader, chatBottom, chatHeaderName, chatHeaderStatus, e -> handleAddContact());
                return;
            }

            contacts.setAll(response.getData());
            initializeCategoryDropdown();
            selectedContact = contacts.get(0);
            selectContact(selectedContact);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private HBox createContactItem(ChatContactDTO contact) {
        HBox root = new HBox(12);
        root.setAlignment(Pos.CENTER_LEFT);
        root.setPadding(new Insets(12));
        root.getStyleClass().add("contact-item");
        root.setUserData(contact.getUser().getUserId());

        VBox avatar = ContactItemUtil.createAvatarWithStatus(contact);
        VBox info = ContactItemUtil.createContactInfoWithMessage(contact);
        Label timeLabel = TimeUtil.createTimeLabel(contact.getLastMessageTime());

        root.getChildren().addAll(avatar, info, timeLabel);
        root.setOnMouseClicked(e -> selectContact(contact));
        return root;
    }

    /* ===================== GROUPS ===================== */
    @FXML
    public void showGroups() {
        showChatSelectionAndView();

        currentView = "groups";
        isGroupChat = true;
        contactsTabButton.getStyleClass().setAll("tab-inactive");
        groupsTabButton.getStyleClass().setAll("tab-active");
        requestsTabButton.getStyleClass().setAll("tab-inactive");

        sortGroupsByLastMessage();

        if (groups.isEmpty()) loadGroupsFromServer();
        else contactList.getChildren().setAll(
                groups.stream()
                        .map(this::createGroupItem)
                        .toList()
        );

        autoSelectFirstGroup();
    }

    private void sortGroupsByLastMessage() {
        groups.sort((g1, g2) ->
                NULL_SAFE_TIME_DESC.compare(
                        g1.getLastMessageTime(),
                        g2.getLastMessageTime()
                )
        );
    }

    private void autoSelectFirstGroup() {
        if (groups.isEmpty()) return;

        GroupChatDTO first = groups.get(0);
        selectGroup(first);
    }

    public void removeGroupFromUI(int groupChatId) {
        // remove from local list
        groups.removeIf(g -> g.getChatId() == groupChatId);

        // if the removed group was selected, clear selection
        if (selectedGroup != null && selectedGroup.getChatId() == groupChatId) {
            selectedGroup = null;
            clearChatView();
        }

        // refresh UI only if user is viewing groups
        if ("groups".equals(currentView)) {
            contactList.getChildren().setAll(
                    groups.stream()
                            .map(this::createGroupItem)
                            .toList()
            );

            autoSelectFirstGroup();
        }
    }

    private void clearChatView() {
        messageList.getChildren().clear();
        chatHeader.setVisible(false);
        chatHeader.setManaged(false);
        chatBottom.setVisible(false);
        chatBottom.setManaged(false);
    }


    private void loadGroupsFromServer() {
        try {
            var response = groupChatClientService.getUserGroups(SessionManager.getCurrentUser().getUserId());
            if (!response.isSuccess() || response.getData() == null || response.getData().isEmpty()) {
                EmptyStates.showEmptyGroupsState(contactList, messageList, chatHeader, chatBottom, chatHeaderName, chatHeaderStatus, e -> handleCreateGroup());
                return;
            }

            groups.setAll(response.getData());
            selectedGroup = groups.get(0);
            selectGroup(selectedGroup);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private HBox createGroupItem(GroupChatDTO group) {
        HBox root = new HBox(12);
        root.setAlignment(Pos.CENTER_LEFT);
        root.setPadding(new Insets(12));
        root.getStyleClass().add("contact-item");
        root.setUserData(group.getChatId());

        Node avatar = ProfilePicUtil.createAvatar(group.getGroupName(), group.getGroupPicture());
        VBox info = new VBox(4);
        info.setAlignment(Pos.CENTER_LEFT);
        Label name = new Label(group.getGroupName());
        name.getStyleClass().add("contact-name");
        Label message = ContactItemUtil.createLastMessageLabel(group.getLastMessageContent());
        message.getStyleClass().add("contact-message");
        info.getChildren().addAll(name, message);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label timeLabel = TimeUtil.createTimeLabel(group.getLastMessageTime());
        timeLabel.getStyleClass().add("contact-time");
        timeLabel.setAlignment(Pos.TOP_RIGHT);

        root.getChildren().addAll(avatar, info, spacer, timeLabel);
        root.setOnMouseClicked(e -> selectGroup(group));
        return root;
    }

    /* ===================== SELECT ===================== */
    private void selectContact(ChatContactDTO contact) {
        if (contact == null) return;
        handleCloseProfile();

        selectedContact = contact;
        selectedGroup = null;
        isGroupChat = false;

        chatHeaderAvatar.setGraphic(ProfilePicUtil.createAvatar(contact.getUser().getUserName(), contact.getUser().getProfilePicturePath()));
        chatHeaderName.setText(contact.getUser().getUserName());
        ChatStatusUtil.updateChatHeaderStatus(chatHeaderStatus, contact.getUser());

        MessageService messageService = new MessageService(messageList, messageScrollPane);
        selectedChatId = messageService.loadMessagesForContact(contact);
    }

    private void selectGroup(GroupChatDTO group) {
        if (group == null) return;
        handleCloseProfile();

        selectedGroup = group;
        selectedContact = null;
        isGroupChat = true;

        chatHeaderAvatar.setGraphic(ProfilePicUtil.createAvatar(group.getGroupName(), group.getGroupPicture()));
        chatHeaderName.setText(group.getGroupName());
        chatHeaderStatus.setText("Group chat");

        GroupMessageService groupMessageService = new GroupMessageService(messageList, messageScrollPane);
        selectedChatId = groupMessageService.loadMessagesForGroup(group);
    }

    /* ===================== ADD NEW CONTACT/GROUP ===================== */
    public void addNewContact(ChatContactDTO newContact) {
        if (contacts.stream().anyMatch(c -> c.getUser().getUserId() == newContact.getUser().getUserId())) return;
        contacts.add(0, newContact);
    }

    public void addNewGroup(GroupChatDTO newGroup) {
//        if (groups.stream().anyMatch(g -> g.getChatId() == newGroup.getChatId())) return;
        groups.add(0, newGroup);
    }

    private void refreshContactListUIFromObservable() {
        Platform.runLater(() -> {
            contactList.getChildren().clear();
            if (currentView.equals("contacts")) {
                contacts.forEach(c -> contactList.getChildren().add(createContactItem(c)));
            } else if (currentView.equals("groups")) {
                groups.forEach(g -> contactList.getChildren().add(createGroupItem(g)));
            }
        });
    }

    private void refreshFriendRequestsUI() {
        if (!currentView.equals("requests")) return;
        contactList.getChildren().clear();
        if (friendRequests.isEmpty()) {
            EmptyStates.showEmptyFriendRequestsState(contactList);
        } else {
            friendRequests.forEach(req -> contactList.getChildren().add(createFriendRequestItem(req)));
        }
    }

    /* ===================== UPDATE LAST MESSAGE ===================== */
    public void updateLastMessageUI(
            int id,
            String content,
            LocalDateTime time,
            boolean seen,
            boolean isGroup,
            int chatId
    ) {
        // 1️⃣ ALWAYS update data
        updateLastMessageInData(id, content, time, seen, isGroup, chatId);

        // 2️⃣ If current tab is not relevant → stop here
        if (isGroup && !"groups".equals(currentView)) return;
        if (!isGroup && !"contacts".equals(currentView)) return;

        // 3️⃣ Update visible UI row (your original logic)
        for (Node node : contactList.getChildren()) {
            if (!(node instanceof HBox row)) continue;

            Object data = row.getUserData();
            if (isGroup && data.equals(chatId) || !isGroup && data.equals(id)) {

                VBox infoBox = (VBox) row.getChildren().get(1);
                Label messageLabel = (Label) infoBox.getChildren().get(1);

                String text = content.length() > 30
                        ? content.substring(0, 30) + "..."
                        : content;

                messageLabel.setText(text);
                messageLabel.getStyleClass().removeAll("empty-last-message", "last-message");
                if (!seen) messageLabel.getStyleClass().add("last-message");

                Label timeLabel = isGroup
                        ? (Label) row.getChildren().get(3)
                        : (Label) row.getChildren().get(2);

                timeLabel.setText(TimeUtil.formatMessageTime(time));

                contactList.getChildren().remove(row);
                contactList.getChildren().add(0, row);
                break;
            }
        }
    }


    private void updateLastMessageInData(
            int id,
            String content,
            LocalDateTime time,
            boolean seen,
            boolean isGroup,
            int chatId
    ) {
        boolean updated = false;

        if (isGroup) {
            for (GroupChatDTO g : groups) {
                if (g.getChatId() == chatId) {
                    g.setLastMessageContent(content);
                    g.setLastMessageTime(time);
                    g.setLastMessageSeen(seen);
                    updated = true;
                    break;
                }
            }

            if (updated) {
                sortGroupsByLastMessage();
            }

        } else {
            for (ChatContactDTO c : contacts) {
                if (c.getUser() != null && c.getUser().getUserId() == id) {
                    c.setLastMessageContent(content);
                    c.setLastMessageTime(time);
                    c.setLastMessageSeen(seen);
                    updated = true;
                    break;
                }
            }

            if (updated) {
                sortContactsByLastMessage();
            }
        }
    }



    /* ===================== OTHER METHODS LIKE SEND MESSAGE, FILE, PROFILE, ETC. ===================== */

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
    private void extractChatToXml() {
        if (messageList.getChildren().isEmpty()) {
            AlertFactory.showError("Can't extract empty chat");
            return;
        }
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.newDocument();

            String username = selectedContact.getUser().getUserName();

            Element root = document.createElement("chat");
            root.setAttribute("contact", username);
            document.appendChild(root);


            DirectoryChooser directoryChooser = new DirectoryChooser();
            directoryChooser.setTitle("Choose export folder");

            File directory = directoryChooser.showDialog(
                    messageList.getScene().getWindow()
            );
            if (directory == null) {
                return;
            }

            messageList.getChildren().forEach(node -> {

                if (node instanceof HBox hbox && !hbox.getChildren().isEmpty()) {

                    Node bubbleNode = hbox.getChildren().getFirst();

                    if (bubbleNode instanceof VBox bubble &&
                            bubble.getChildren().size() >= 2 &&
                            (bubble.getChildren().get(0) instanceof Label || bubble.getChildren().get(0) instanceof HBox) &&
                            bubble.getChildren().get(1) instanceof Label timeLabel) {


                        boolean sentByMe = bubble.getStyleClass().contains("message-container-sent");
                        var dataType = bubble.getChildren().getFirst();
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
            });
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();

            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");

            DOMSource source = new DOMSource(document);
            StreamResult result = new StreamResult(new File(directory, username + ".xml"));

            transformer.transform(source, result);

        } catch (ParserConfigurationException e) {
            e.printStackTrace();
        } catch (TransformerException e) {
            throw new RuntimeException(e);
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


    private void acceptRequest(IncomingFriendRequestDTO req) {
        try {
            contactClientService.acceptFriendRequest(req.getSenderId(), SessionManager.getCurrentUser().getUserId());
            friendRequests.removeIf(r -> r.getSenderId() == req.getSenderId());

            // Get the user dto model
            BaseResponse<UserDTO> user = RmiManager.getInstance().getUserService().findUserById(req.getSenderId());
            if(user.isSuccess()){
                contacts.add(0, new ChatContactDTO(user.getData(), null));
            }

            // Switch to contact list
            showContacts();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void rejectRequest(IncomingFriendRequestDTO req) {
        try {
            contactClientService.rejectFriendRequest(req.getSenderId(), SessionManager.getCurrentUser().getUserId());
            friendRequests.removeIf(r -> r.getSenderId() == req.getSenderId());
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


    @FXML
    private void handleFormatOptions(ActionEvent event) {
        EmojiService emojiService = new EmojiService(messageInput);
        emojiService.handleShowEmoji(event);
    }

    public void loadFriendRequestsFromServer() {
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

    @FXML
    private void handleAddContact() {
        try {
            PopupWindowFactory.showPopUpWindow("Add New Contacts", "/fxml/add-contact-view.fxml");
        } catch (RuntimeException e) {
            System.out.println("Failed to load the add contacts pop-up window: " + e.getMessage());
        }
    }


    @FXML
    private void handleCreateGroup() {
        try {
            PopupWindowFactory.showPopUpWindow("Create Group Chat", "/fxml/create-group-chat-view.fxml",
                    (CreateGroupChatController controller) -> {
                        controller.setOnGroupCreated(newGroup -> {
                            // Add the new group to the sender's list
                            if (groups.stream().noneMatch(g -> g.getChatId() == newGroup.getChatId())) {
                                groups.add(0, newGroup);
                                showGroups();
                            }
                        });
                    }
            );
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

    private void refreshGroupListUI() {
        contactList.getChildren().clear();
        groups.forEach(g -> contactList.getChildren().add(createGroupItem(g)));
        chatHeader.setVisible(true);
        chatHeader.setManaged(true);
        chatBottom.setVisible(true);
        chatBottom.setManaged(true);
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

    private void handleOpenSettings() {
        try {
            PopupWindowFactory.showPopUpWindow("Settings", "/fxml/settings-view.fxml");
        } catch (RuntimeException e) {
            AlertFactory.showError("Failed to open Settings: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void showFriendRequests() {
        currentView = "requests";
        isGroupChat = false;
        contactsTabButton.getStyleClass().setAll("tab-inactive");
        groupsTabButton.getStyleClass().setAll("tab-inactive");
        requestsTabButton.getStyleClass().setAll("tab-active");

        // CLEAR RIGHT SIDE
        clearChatSelectionAndView();

        // Fetch from server only if first load
        if (friendRequests.isEmpty()) loadFriendRequestsFromServer();
        else refreshFriendRequestsUI();
    }

    private void clearChatSelectionAndView() {
        messageScrollPane.setVisible(false);

        chatHeader.setVisible(false);
        chatHeader.setManaged(false);

        chatBottom.setVisible(false);
        chatBottom.setManaged(false);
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

    private void setupSendButton() {
        sendMessageButton.disableProperty().bind(
                Bindings.createBooleanBinding(
                        () -> messageInput.getText().trim().isEmpty(),
                        messageInput.textProperty()
                )
        );
    }
}
