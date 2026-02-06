package com.iti.jets.common.rmi.server;

import com.iti.jets.common.dto.model.GroupChatDTO;
import com.iti.jets.common.dto.model.MessageDTO;
import com.iti.jets.common.dto.model.UserDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.BaseResponseWithListData;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * RMI interface for group chat operations
 */
public interface IGroupChatService extends Remote {

    /**
     * Creates a new group chat
     *
     * @param groupName        The name of the group
     * @param groupDescription Optional description
     * @param groupPicture     Optional picture path
     * @param adminId          The user creating the group
     * @param memberIds        List of user IDs to add (must include at least one)
     * @return Response with created group or error
     * @throws RemoteException if remote communication fails
     */
    BaseResponse<GroupChatDTO> createGroupChat(
            String groupName,
            String groupDescription,
            String groupPicture,
            int adminId,
            List<Integer> memberIds
    ) throws RemoteException;

    /**
     * Opens a group chat and retrieves messages
     *
     * @param groupId The group ID
     * @param userId  The user requesting to open the chat
     * @return Response with list of messages
     * @throws RemoteException if remote communication fails
     */
    BaseResponseWithListData<MessageDTO> openGroupChat(int groupId, int userId) throws RemoteException;

    /**
     * Sends a message in a group chat
     *
     * @param message The message to send
     * @return Response indicating success or failure
     * @throws RemoteException if remote communication fails
     */
    BaseResponse<Void> sendGroupMessage(MessageDTO message) throws RemoteException;

    /**
     * Gets all groups for a user
     *
     * @param userId The user ID
     * @return Response with list of groups
     * @throws RemoteException if remote communication fails
     */
    BaseResponseWithListData<GroupChatDTO> getUserGroups(int userId) throws RemoteException;

    /**
     * Adds a member to a group (admin only)
     *
     * @param chatId      The chat ID of the group
     * @param newMemberId The user ID to add
     * @param requesterId The user requesting the action (must be admin)
     * @return Response indicating success or failure
     * @throws RemoteException if remote communication fails
     */
    BaseResponse<Void> addGroupMember(int chatId, int newMemberId, int requesterId) throws RemoteException;

    /**
     * Removes a member from a group (admin or self-removal)
     *
     * @param chatId      The chat ID of the group
     * @param memberId    The user ID to remove
     * @param requesterId The user requesting the action
     * @return Response indicating success or failure
     * @throws RemoteException if remote communication fails
     */
    BaseResponse<Void> removeGroupMember(int chatId, int memberId, int requesterId) throws RemoteException;

    /**
     * Updates group information (admin only)
     *
     * @param groupChatDTO The updated group information
     * @param requesterId  The user requesting the update (must be admin)
     * @return Response indicating success or failure
     * @throws RemoteException if remote communication fails
     */
    BaseResponse<Void> updateGroupInfo(GroupChatDTO groupChatDTO, int requesterId) throws RemoteException;

    /**
     * Gets all members of a group
     *
     * @param chatId      The chat ID
     * @param requesterId The user requesting (must be a member)
     * @return Response with list of member IDs
     * @throws RemoteException if remote communication fails
     */
    BaseResponseWithListData<UserDTO> getGroupMembers(int chatId, int requesterId) throws RemoteException;
}