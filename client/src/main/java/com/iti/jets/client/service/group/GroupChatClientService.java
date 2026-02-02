package com.iti.jets.client.service.group;

import com.iti.jets.client.network.RmiManager;
import com.iti.jets.common.dto.model.GroupChatDTO;
import com.iti.jets.common.dto.model.MessageDTO;
import com.iti.jets.common.dto.model.UserDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
import com.iti.jets.common.rmi.server.IGroupChatService;

import java.rmi.RemoteException;
import java.util.List;

public class GroupChatClientService {

    private final IGroupChatService groupChatService;

    public GroupChatClientService() {
        this.groupChatService = RmiManager.getInstance().getGroupChatService();
    }

    public BaseResponse<GroupChatDTO> createGroupChat(
            String groupName,
            String groupDescription,
            String groupPicture,
            int adminId,
            List<Integer> memberIds) throws RemoteException {
        return groupChatService.createGroupChat(groupName, groupDescription, groupPicture, adminId, memberIds);
    }

    public BaseResponseWithListData<MessageDTO> openGroupChat(int groupId, int userId) throws RemoteException {
        return groupChatService.openGroupChat(groupId, userId);
    }

    public BaseResponse<Void> sendGroupMessage(MessageDTO message) throws RemoteException {
        return groupChatService.sendGroupMessage(message);
    }

    public BaseResponseWithListData<GroupChatDTO> getUserGroups(int userId) throws RemoteException {
        return groupChatService.getUserGroups(userId);
    }

    public BaseResponse<Void> addGroupMember(int chatId, int newMemberId, int requesterId) throws RemoteException {
        return groupChatService.addGroupMember(chatId, newMemberId, requesterId);
    }

    public BaseResponse<Void> removeGroupMember(int chatId, int memberId, int requesterId) throws RemoteException {
        return groupChatService.removeGroupMember(chatId, memberId, requesterId);
    }

    public BaseResponse<Void> updateGroupInfo(GroupChatDTO groupChatDTO, int requesterId) throws RemoteException {
        return groupChatService.updateGroupInfo(groupChatDTO, requesterId);
    }

    public BaseResponseWithListData<UserDTO> getGroupMembers(int chatId, int requesterId) throws RemoteException {
        return groupChatService.getGroupMembers(chatId, requesterId);
    }
}