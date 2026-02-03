package com.iti.jets.server.service.rmi;

import com.iti.jets.common.dto.model.GroupChatDTO;
import com.iti.jets.common.dto.model.MessageDTO;
import com.iti.jets.common.dto.model.NotificationDTO;
import com.iti.jets.common.dto.model.UserDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
import com.iti.jets.common.enums.NotificationType;
import com.iti.jets.common.rmi.server.IGroupChatService;
import com.iti.jets.server.service.business.GroupChatBusinessService;
import com.iti.jets.server.service.business.NotificationBusinessService;
import com.iti.jets.server.util.ClientManager;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDateTime;
import java.util.List;

public class GroupChatService extends UnicastRemoteObject implements IGroupChatService {

    private final GroupChatBusinessService groupChatBusinessService;
    private final NotificationBusinessService notificationBusinessService;
    private final ChatService chatService;
    private final ClientManager clientManager;

    public GroupChatService(GroupChatBusinessService groupChatBusinessService, NotificationBusinessService notificationBusinessService, ChatService chatService) throws RemoteException {
        //        super(0,new SslRMIClientSocketFactory(),
//                new SslRMIServerSocketFactory());
        this.groupChatBusinessService = groupChatBusinessService;
        this.notificationBusinessService = notificationBusinessService;
        this.chatService = chatService;
        this.clientManager = ClientManager.getInstance();
    }

    @Override
    public BaseResponse<GroupChatDTO> createGroupChat(
            String groupName,
            String groupDescription,
            String groupPicture,
            int adminId,
            List<Integer> memberIds) throws RemoteException {

        BaseResponse<GroupChatDTO> res =
                groupChatBusinessService.handleCreateGroupChat(
                        groupName,
                        groupDescription,
                        groupPicture,
                        adminId,
                        memberIds
                );

        if (!res.isSuccess()) {
            return res;
        }

        GroupChatDTO group = res.getData();

        for (Integer memberId : memberIds) {

            // Do not notify admin (optional but best practice)
            if (memberId == adminId) continue;

            // Save notification in DB
            NotificationDTO notification = new NotificationDTO();
            notification.setReceiverId(memberId);
            notification.setSenderId(adminId);
            notification.setNotificationType(NotificationType.INVITATION);
            notification.setContent(
                    "You were added to a new group: " + group.getGroupName()
            );
            notification.setTime(LocalDateTime.now());

            notificationBusinessService.sendNotificationLogic(notification);

            // Real-time group update
            clientManager.notifyNewGroupMembers(group, List.of(memberId));
        }

        return res;
    }


    @Override
    public BaseResponseWithListData<MessageDTO> openGroupChat(int groupId, int userId) throws RemoteException {
        return groupChatBusinessService.handleOpenGroupChat(groupId, userId);
    }

    @Override
    public BaseResponse<Void> sendGroupMessage(MessageDTO message) throws RemoteException {

        return chatService.sendMessage(message, true);
    }

    @Override
    public BaseResponseWithListData<GroupChatDTO> getUserGroups(int userId) throws RemoteException {
        return groupChatBusinessService.handleGetUserGroups(userId);
    }

    @Override
    public BaseResponse<Void> addGroupMember(int chatId, int newMemberId, int requesterId) throws RemoteException {
        return groupChatBusinessService.handleAddGroupMember(chatId, newMemberId, requesterId);
    }

    @Override
    public BaseResponse<Void> removeGroupMember(int chatId, int memberId, int requesterId) throws RemoteException {
        return groupChatBusinessService.handleRemoveGroupMember(chatId, memberId, requesterId);
    }

    @Override
    public BaseResponse<Void> updateGroupInfo(GroupChatDTO groupChatDTO, int requesterId) throws RemoteException {
        return groupChatBusinessService.handleUpdateGroupInfo(groupChatDTO, requesterId);
    }

    @Override
    public BaseResponseWithListData<UserDTO> getGroupMembers(int chatId, int requesterId) throws RemoteException {
        return groupChatBusinessService.handleGetGroupMembers(chatId, requesterId);
    }
}