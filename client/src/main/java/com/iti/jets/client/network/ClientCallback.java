package com.iti.jets.client.network;

import com.iti.jets.client.controller.ChatController;
import com.iti.jets.client.service.GroupMessageService;
import com.iti.jets.client.service.MessageService;
import com.iti.jets.client.util.ui.NotificationService;
import com.iti.jets.client.service.UpdateStatusService;
import com.iti.jets.client.util.AlertFactory;
import com.iti.jets.common.dto.model.GroupChatDTO;
import com.iti.jets.common.dto.model.MessageDTO;
import com.iti.jets.common.dto.model.UserDTO;
import com.iti.jets.common.dto.request.UpdateUserDataRequestDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.ChatContactDTO;
import com.iti.jets.common.dto.response.IncomingFriendRequestDTO;
import com.iti.jets.common.enums.ChatType;
import com.iti.jets.common.enums.MessageType;
import com.iti.jets.common.enums.UserStatus;
import com.iti.jets.common.rmi.client.IClientCallback;
import javafx.application.Platform;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

/**
 * Client callback implementation for receiving server notifications
 */
public class ClientCallback extends UnicastRemoteObject implements IClientCallback {

    private static ClientCallback instance;
    private ChatController chatController;

    private ClientCallback() throws RemoteException {
//        super(0,new SslRMIClientSocketFactory(), new SslRMIServerSocketFactory());
    }

    public void setChatController(ChatController controller) {
        this.chatController = controller;
    }

    public static ClientCallback getInstance() throws RemoteException {
        if (instance == null) {
            try {
                instance = new ClientCallback();
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
        return instance;
    }

    @Override
    public void onBroadcastMessage(String message) throws RemoteException {
        Platform.runLater(() -> {
            AlertFactory.showAlert(
                    javafx.scene.control.Alert.AlertType.INFORMATION,
                    "Server Broadcast",
                    message
            );
        });
    }

    @Override
    public void onServerShutdown(String message) throws RemoteException {
        Platform.runLater(() -> {
            AlertFactory.showAlert(
                    javafx.scene.control.Alert.AlertType.WARNING,
                    "Server Shutdown",
                    message + "\n\nThe application will now close."
            );

            Thread t = new Thread(() -> {
                try {
                    Thread.sleep(2000);
                    Platform.runLater(() -> {
                        UpdateStatusService updateStatusService = new UpdateStatusService();
                        updateStatusService.updateStatus(UserStatus.OFFLINE);

                        javafx.stage.Stage stage =
                                (javafx.stage.Stage) javafx.stage.Window.getWindows().get(0);
                        if (stage != null) {
                            stage.close();
                        }
                        Platform.exit();
                        System.exit(0);
                    });
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    Platform.runLater(() -> {
                        Platform.exit();
                        System.exit(0);
                    });
                }
            });
            t.setDaemon(true); // makes the thread not block JVM exit
            t.start();
        });
    }

    @Override
    public void onStatusUpdate(int userId, UserStatus newStatus) throws RemoteException {
        if (chatController != null) {
            Platform.runLater(() -> chatController.updateUserStatusUI(userId, newStatus));
        }
    }

    @Override
    public void onMessageReceived(MessageDTO message) throws RemoteException {
        if (message != null) {
            Platform.runLater(() -> {
                if (!chatController.chatHeader.isVisible()){
                    chatController.chatHeader.setVisible(true);
                    chatController.chatHeader.setManaged(true);

                    chatController.chatBottom.setVisible(true);
                    chatController.chatBottom.setManaged(true);
                }

                MessageService messageService = new MessageService(chatController.messageList, chatController.messageScrollPane);
                try {

                    ChatType chatType = messageService.getChatType(message.getChatId());
                    if (chatType == ChatType.DIRECT) {

                        chatController.updateLastMessageUI(
                                message.getSenderId(),
                                message.getContent(),
                                message.getSentAt(),
                                false
                        );

                        NotificationService.add(
                                "New message from " + message.getSender().getUserName()
                        );
                        chatController.notificationBadge.setVisible(true);

                        if (chatController.selectedContact == null ||
                                chatController.selectedContact.getUser().getUserId() != message.getSenderId()) {
                            return;
                        }


                        if (message.getMessageType() == MessageType.FILE) {
                            messageService.addFileMessage(message, false);
                        } else {
                            messageService.addMessage(message, false);
                        }

                    } else {

//                        NotificationService.add(
//                                "New message in group " + message.getChatId()
//                        );
//                        chatController.notificationBadge.setVisible(true);

                        NotificationService.add(
                                "New message from " + message.getSender().getUserName() + " in a group"
                        );
                        chatController.notificationBadge.setVisible(true);

                        if (chatController.selectedGroup == null ||
                                chatController.selectedGroup.getChatId() != message.getChatId()) {
                            return;
                        }

                        GroupMessageService groupMessageService = new GroupMessageService(chatController.messageList, chatController.messageScrollPane);

                        if (message.getMessageType() == MessageType.FILE) {
                            groupMessageService.addGroupFileMessage(message, false);
                        } else {
                            groupMessageService.addGroupMessage(message, false);
                        }
                    }
                } catch (RuntimeException e) {
                    e.printStackTrace();
                    AlertFactory.showError(e.getMessage());
                }
            });
        }
    }

    @Override
    public void onUserDataUpdate(UpdateUserDataRequestDTO request) throws RemoteException {
        Platform.runLater(() -> chatController.updateUserData(request));
    }

    @Override
    public void onFriendAdded(int friendId) throws RemoteException {

        BaseResponse<UserDTO> res = RmiManager.getInstance()
                .getUserService().findUserById(friendId);

        if (res.isSuccess()) {
            UserDTO user = res.getData();
            ChatContactDTO newContact = new ChatContactDTO(user, null);

            Platform.runLater(() -> {
                chatController.addNewContact(newContact);

                NotificationService.add("You have a new friend: " + user.getUserName());
                chatController.notificationBadge.setVisible(true);
            });
        }
    }

    @Override
    public void onGroupCreated(GroupChatDTO group) throws RemoteException {
        if (chatController != null) {
            Platform.runLater(() -> {
                chatController.addNewGroup(group);

                NotificationService.add("You were added to a new group: " + group.getGroupName());
                chatController.notificationBadge.setVisible(true);
            });
        }
    }
//
//    @Override
//    public void onFriendRequestReceived(IncomingFriendRequestDTO request) throws RemoteException {
//        Platform.runLater(() -> {
//            if (chatController != null) {
//                // Show notification
//                NotificationService.add(
//                        request.getSenderName() + " has sent you a friend request"
//                );
//
//                // Show the badge
//                chatController.notificationBadge.setVisible(true);
//
//                // Update the requests tab if currently viewing it
//                if ("requests".equals(chatController.currentView)) {
//                    chatController.loadFriendRequests();
//                }
//            }
//        });
//    }
}