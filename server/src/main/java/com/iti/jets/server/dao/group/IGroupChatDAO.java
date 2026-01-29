package com.iti.jets.server.dao.group;

import com.iti.jets.server.model.entity.GroupChatEntity;

import java.util.List;
import java.util.Optional;

public interface IGroupChatDAO {

    /**
     * Creates a new group chat with the specified members
     * @param groupName The name of the group
     * @param groupDescription Optional description of the group
     * @param groupPicture Optional group picture path
     * @param adminId The user ID of the group admin (creator)
     * @param memberIds List of user IDs to add to the group (must include at least one contact)
     * @return The created GroupChatEntity with the generated group_id and chat_id, or null if failed
     */
    Optional<GroupChatEntity> createGroupChat(
            String groupName,
            String groupDescription,
            String groupPicture,
            int adminId,
            List<Integer> memberIds
    );

    /**
     * Adds a new member to an existing group chat
     * @param chatId The chat ID of the group
     * @param userId The user ID to add
     * @return true if successful, false otherwise
     */
    boolean addGroupMember(int chatId, int userId);

    /**
     * Removes a member from a group chat
     * @param chatId The chat ID of the group
     * @param userId The user ID to remove
     * @return true if successful, false otherwise
     */
    boolean removeGroupMember(int chatId, int userId);

    /**
     * Updates group chat information
     * @param groupChat The group chat entity with updated information
     * @return true if successful, false otherwise
     */
    boolean updateGroupChat(GroupChatEntity groupChat);

    /**
     * Gets all group chats for a specific user
     * @param userId The user ID
     * @return List of group chats the user is a member of
     */
    List<GroupChatEntity> getUserGroupChats(int userId);

    /**
     * Gets group chat details by group ID
     * @param groupId The group ID
     * @return Optional containing the group chat entity if found
     */
    Optional<GroupChatEntity> getGroupChatById(int groupId);

    /**
     * Gets group chat details by chat ID
     * @param chatId The chat ID
     * @return Optional containing the group chat entity if found
     */
    Optional<GroupChatEntity> getGroupChatByChatId(int chatId);

    /**
     * Gets all members of a group chat
     * @param chatId The chat ID
     * @return List of user IDs in the group
     */
    List<Integer> getGroupMembers(int chatId);

    /**
     * Checks if a user is a member of a group
     * @param chatId The chat ID
     * @param userId The user ID to check
     * @return true if user is a member, false otherwise
     */
    boolean isGroupMember(int chatId, int userId);


}