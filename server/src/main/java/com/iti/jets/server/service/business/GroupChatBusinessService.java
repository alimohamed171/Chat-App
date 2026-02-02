package com.iti.jets.server.service.business;

import com.iti.jets.common.dto.model.GroupChatDTO;
import com.iti.jets.common.dto.model.MessageDTO;
import com.iti.jets.common.dto.model.UserDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
import com.iti.jets.server.dao.chat.IChatDAO;
import com.iti.jets.server.dao.group.IGroupChatDAO;
import com.iti.jets.server.dao.user.IUserDAO;
import com.iti.jets.server.mapper.GroupChatMapper;
import com.iti.jets.server.mapper.MessageMapper;
import com.iti.jets.server.mapper.UserMapper;
import com.iti.jets.server.model.entity.GroupChatEntity;
import com.iti.jets.server.model.entity.MessageEntity;
import com.iti.jets.server.model.entity.UserEntity;
import com.iti.jets.server.util.ResponseFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GroupChatBusinessService {
    private final IGroupChatDAO groupChatDao;
    private final IChatDAO chatDao;
    private final IUserDAO userDao;

    public GroupChatBusinessService(IGroupChatDAO groupChatDao, IChatDAO chatDao, IUserDAO userDao) {
        this.groupChatDao = groupChatDao;
        this.chatDao = chatDao;
        this.userDao = userDao;
    }

    public BaseResponse<GroupChatDTO> handleCreateGroupChat(
            String groupName,
            String groupDescription,
            String groupPicture,
            int adminId,
            List<Integer> memberIds) {

        // Validation
        if (groupName == null || groupName.trim().isEmpty()) {
            return ResponseFactory.failureResponse("Group name is required");
        }

        if (memberIds == null || memberIds.isEmpty()) {
            return ResponseFactory.failureResponse("At least one member is required");
        }

        try {
            Optional<GroupChatEntity> optionalGroup = groupChatDao.createGroupChat(
                    groupName,
                    groupDescription,
                    groupPicture,
                    adminId,
                    memberIds
            );

            if (optionalGroup.isPresent()) {
                GroupChatDTO groupChatDTO = GroupChatMapper.INSTANCE.toDto(optionalGroup.get());
                return ResponseFactory.successResponse(
                        groupChatDTO,
                        "Group created successfully"
                );
            } else {
                return ResponseFactory.failureResponse("Failed to create group");
            }

        } catch (IllegalArgumentException e) {
            return ResponseFactory.failureResponse(e.getMessage());
        } catch (Exception e) {
            return ResponseFactory.failureResponse("An error occurred while creating the group");
        }
    }

    public BaseResponseWithListData<MessageDTO> handleOpenGroupChat(int groupId, int userId) {

        // Get group details
        Optional<GroupChatEntity> optionalGroup = groupChatDao.getGroupChatById(groupId);

        if (optionalGroup.isEmpty()) {
            return ResponseFactory.failureResponseWithListData("Group not found");
        }

        GroupChatEntity group = optionalGroup.get();
        int chatId = group.getChatId();

        // Verify user is a member of the group
        if (!groupChatDao.isGroupMember(chatId, userId)) {
            return ResponseFactory.failureResponseWithListData("You are not a member of this group");
        }

        // Get messages
        List<MessageEntity> messageEntities = chatDao.getMessages(chatId);

        return ResponseFactory.successResponseWithListData(
                MessageMapper.INSTANCE.toDtoList(messageEntities),
                "Messages loaded successfully"
        );
    }

    public BaseResponse<Void> handleSendGroupMessage(MessageDTO message) {

        if (message == null) {
            return ResponseFactory.failureResponse("Empty message");
        }

        if (message.getContent() == null) {
            return ResponseFactory.failureResponse("Empty message content");
        }

        // Verify sender is a member of the group chat
        if (!groupChatDao.isGroupMember(message.getChatId(), message.getSenderId())) {
            return ResponseFactory.failureResponse("You are not a member of this group");
        }

        boolean isSaved = chatDao.sendMessage(MessageMapper.INSTANCE.toMessageEntity(message));

        if (isSaved) {
            return ResponseFactory.successResponse(null, "Message sent successfully");
        } else {
            return ResponseFactory.failureResponse("Can't send message");
        }
    }

    public BaseResponseWithListData<GroupChatDTO> handleGetUserGroups(int userId) {

        List<GroupChatEntity> groupEntities = groupChatDao.getUserGroupChats(userId);

        System.out.println("handleGetUserGroups");
        System.out.println(groupEntities);

        return ResponseFactory.successResponseWithListData(
                GroupChatMapper.INSTANCE.toDtoList(groupEntities),
                "Groups loaded successfully"
        );
    }


    public BaseResponse<Void> handleAddGroupMember(int chatId, int newMemberId, int requesterId) {

        // Verify requester is admin
        Optional<GroupChatEntity> optionalGroup = groupChatDao.getGroupChatByChatId(chatId);

        if (optionalGroup.isEmpty()) {
            return ResponseFactory.failureResponse("Group not found");
        }

        GroupChatEntity group = optionalGroup.get();

        if (group.getAdminId() != requesterId) {
            return ResponseFactory.failureResponse("Only admin can add members");
        }

        // Check if user is already a member
        if (groupChatDao.isGroupMember(chatId, newMemberId)) {
            return ResponseFactory.failureResponse("User is already a member");
        }

        boolean isAdded = groupChatDao.addGroupMember(chatId, newMemberId);

        if (isAdded) {
            return ResponseFactory.successResponse(null, "Member added successfully");
        } else {
            return ResponseFactory.failureResponse("Failed to add member");
        }
    }


    public BaseResponse<Void> handleRemoveGroupMember(int chatId, int memberId, int requesterId) {

        // Get group details
        Optional<GroupChatEntity> optionalGroup = groupChatDao.getGroupChatByChatId(chatId);

        if (optionalGroup.isEmpty()) {
            return ResponseFactory.failureResponse("Group not found");
        }

        GroupChatEntity group = optionalGroup.get();

        // Admin can remove anyone, or users can remove themselves
        if (group.getAdminId() != requesterId && memberId != requesterId) {
            return ResponseFactory.failureResponse("Only admin can remove members");
        }

        // Prevent admin from removing themselves
        if (memberId == group.getAdminId()) {
            return ResponseFactory.failureResponse("Admin cannot leave the group");
        }

        boolean isRemoved = groupChatDao.removeGroupMember(chatId, memberId);

        if (isRemoved) {
            return ResponseFactory.successResponse(null, "Member removed successfully");
        } else {
            return ResponseFactory.failureResponse("Failed to remove member");
        }
    }


    public BaseResponse<Void> handleUpdateGroupInfo(GroupChatDTO groupChatDTO, int requesterId) {

        if (groupChatDTO == null || groupChatDTO.getGroupId() == 0) {
            return ResponseFactory.failureResponse("Invalid group data");
        }

        // Get current group
        Optional<GroupChatEntity> optionalGroup = groupChatDao.getGroupChatById(groupChatDTO.getGroupId());

        if (optionalGroup.isEmpty()) {
            return ResponseFactory.failureResponse("Group not found");
        }

        GroupChatEntity group = optionalGroup.get();

        // Verify requester is admin
        if (group.getAdminId() != requesterId) {
            return ResponseFactory.failureResponse("Only admin can update group information");
        }

        // Update fields
        if (groupChatDTO.getGroupName() != null && !groupChatDTO.getGroupName().trim().isEmpty()) {
            group.setGroupName(groupChatDTO.getGroupName());
        }
        group.setGroupDescription(groupChatDTO.getGroupDescription());
        group.setGroupPicture(groupChatDTO.getGroupPicture());

        boolean isUpdated = groupChatDao.updateGroupChat(group);

        if (isUpdated) {
            return ResponseFactory.successResponse(null, "Group updated successfully");
        } else {
            return ResponseFactory.failureResponse("Failed to update group");
        }
    }


    public BaseResponseWithListData<UserDTO> handleGetGroupMembers(int chatId, int requesterId) {

        // Verify requester is a member
        if (!groupChatDao.isGroupMember(chatId, requesterId)) {
            return ResponseFactory.failureResponseWithListData("You are not a member of this group");
        }

        List<Integer> members = groupChatDao.getGroupMembers(chatId);

        List<UserDTO> users = new ArrayList<>();
        for (Integer member : members) {
            Optional<UserEntity> ue = userDao.findById(member);
            ue.ifPresent(userEntity -> users.add(UserMapper.INSTANCE.toUserDTO(userEntity)));
        }

        return ResponseFactory.successResponseWithListData(
                users,
                "Members loaded successfully"
        );
    }
}