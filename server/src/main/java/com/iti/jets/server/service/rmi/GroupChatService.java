package com.iti.jets.server.service.rmi;

import com.iti.jets.common.dto.model.GroupChatDTO;
import com.iti.jets.common.dto.model.MessageDTO;
import com.iti.jets.common.dto.model.UserDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
import com.iti.jets.common.rmi.server.IGroupChatService;
import com.iti.jets.server.service.business.GroupChatBusinessService;
import com.iti.jets.server.util.ClientManager;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class GroupChatService extends UnicastRemoteObject implements IGroupChatService {

    private final GroupChatBusinessService groupChatBusinessService;
    private final ChatService chatService;
    private final ClientManager clientManager;

    public GroupChatService(GroupChatBusinessService groupChatBusinessService, ChatService chatService) throws RemoteException {
        //        super(0,new SslRMIClientSocketFactory(),
//                new SslRMIServerSocketFactory());
        this.groupChatBusinessService = groupChatBusinessService;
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

        BaseResponse<GroupChatDTO> res = groupChatBusinessService.handleCreateGroupChat(
                groupName,
                groupDescription,
                groupPicture,
                adminId,
                memberIds
        );

        if(res.isSuccess()){
            clientManager.notifyNewGroupMembers(res.getData(), memberIds);
        }
        return res;
    }

    @Override
    public BaseResponseWithListData<MessageDTO> openGroupChat(int groupId, int userId) throws RemoteException {
        return groupChatBusinessService.handleOpenGroupChat(groupId, userId);
    }

    @Override
    public BaseResponse<Void> sendGroupMessage(MessageDTO message) throws RemoteException {

        return chatService.sendMessage(message);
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